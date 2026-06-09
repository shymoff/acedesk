package pl.korty.tennis.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.service.CourtService;
import pl.korty.tennis.service.ReservationService;
import pl.korty.tennis.service.UserService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    /** Godziny otwarcia kortów – siatka rezerwacji generowana co 1h. */
    private static final int OPEN_HOUR = 8;
    private static final int CLOSE_HOUR = 22;

    private final ReservationService reservationService;
    private final CourtService courtService;
    private final UserService userService;

    public ReservationController(ReservationService reservationService, CourtService courtService,
                                 UserService userService) {
        this.reservationService = reservationService;
        this.courtService = courtService;
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        User current = userService.currentUser();
        boolean admin = isAdmin(current);
        List<Reservation> reservations = admin
                ? reservationService.findAll()
                : reservationService.findByUser(current);
        model.addAttribute("reservations", reservations);
        model.addAttribute("admin", admin);
        return "reservations/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long courtId,
                          @RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                          @RequestParam(required = false)
                          @DateTimeFormat(pattern = "HH:mm") LocalTime start,
                          @RequestParam(required = false)
                          @DateTimeFormat(pattern = "HH:mm") LocalTime end,
                          Model model) {
        Reservation r = new Reservation();
        if (courtId != null) {
            Court c = new Court();
            c.setId(courtId);
            r.setCourt(c);
        }
        if (date != null) r.setDate(date);
        if (start != null) r.setStartTime(start);
        if (end != null) r.setEndTime(end);
        model.addAttribute("reservation", r);
        model.addAttribute("courts", courtService.findActive());
        model.addAttribute("today", LocalDate.now().toString());
        model.addAttribute("currentUser", userService.currentUser());
        return "reservations/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute Reservation reservation, BindingResult result,
                       Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("courts", courtService.findActive());
            model.addAttribute("today", LocalDate.now().toString());
            model.addAttribute("currentUser", userService.currentUser());
            return "reservations/form";
        }
        try {
            User current = userService.currentUser();
            reservation.setUser(current);
            reservation.setPlayerName(current.getFullName());
            reservation.setPhone(current.getPhone());
            reservationService.save(reservation);
            ra.addFlashAttribute("success", "Rezerwacja została zapisana.");
            return "redirect:/reservations";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("courts", courtService.findActive());
            model.addAttribute("today", LocalDate.now().toString());
            model.addAttribute("currentUser", userService.currentUser());
            return "reservations/form";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes ra) {
        User current = userService.currentUser();
        Reservation r = reservationService.findById(id);
        if (!isAdmin(current) && (r.getUser() == null || !r.getUser().getId().equals(current.getId()))) {
            ra.addFlashAttribute("error", "Możesz anulować tylko własne rezerwacje.");
            return "redirect:/reservations";
        }
        reservationService.cancel(id);
        ra.addFlashAttribute("success", "Rezerwacja została anulowana.");
        return "redirect:/reservations";
    }

    @GetMapping("/calendar")
    public String calendar(@RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                           Model model) {
        LocalDate selected = date != null ? date : LocalDate.now();
        Map<Long, List<Reservation>> byCourtId = reservationService.findByDate(selected).stream()
                .filter(r -> r.getStatus() == Reservation.Status.ACTIVE)
                .collect(Collectors.groupingBy(r -> r.getCourt().getId()));

        List<Court> courts = courtService.findActive();
        Map<Long, List<Slot>> slotsByCourt = new LinkedHashMap<>();
        for (Court court : courts) {
            List<Reservation> dayReservations = byCourtId.getOrDefault(court.getId(), List.of());
            slotsByCourt.put(court.getId(), buildSlots(dayReservations));
        }

        model.addAttribute("selectedDate", selected);
        model.addAttribute("courts", courts);
        model.addAttribute("slotsByCourt", slotsByCourt);
        model.addAttribute("prevDate", selected.minusDays(1));
        model.addAttribute("nextDate", selected.plusDays(1));
        model.addAttribute("today", LocalDate.now());
        return "reservations/calendar";
    }

    /** Buduje godzinową siatkę slotów dla jednego kortu, oznaczając zajęte istniejącymi rezerwacjami. */
    private List<Slot> buildSlots(List<Reservation> dayReservations) {
        List<Slot> slots = new ArrayList<>();
        for (int hour = OPEN_HOUR; hour < CLOSE_HOUR; hour++) {
            LocalTime start = LocalTime.of(hour, 0);
            LocalTime end = LocalTime.of(hour + 1, 0);
            Reservation occupying = dayReservations.stream()
                    .filter(r -> r.getStartTime().isBefore(end) && r.getEndTime().isAfter(start))
                    .findFirst()
                    .orElse(null);
            slots.add(new Slot(start, end, occupying));
        }
        return slots;
    }

    private boolean isAdmin(User user) {
        return user != null && user.getRole() == User.Role.ADMIN;
    }

    /** Pojedynczy godzinowy slot w kalendarzu: wolny lub zajęty przez rezerwację. */
    public static class Slot {
        private final LocalTime start;
        private final LocalTime end;
        private final Reservation reservation;

        public Slot(LocalTime start, LocalTime end, Reservation reservation) {
            this.start = start;
            this.end = end;
            this.reservation = reservation;
        }

        public LocalTime getStart() { return start; }
        public LocalTime getEnd() { return end; }
        public boolean isTaken() { return reservation != null; }
        public Reservation getReservation() { return reservation; }
        public String getLabel() {
            return start.toString().substring(0, 5) + "–" + end.toString().substring(0, 5);
        }
    }
}
