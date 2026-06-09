package pl.korty.tennis.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.entity.User;
import pl.korty.tennis.service.CourtService;
import pl.korty.tennis.service.ReservationService;
import pl.korty.tennis.service.UserService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    private final CourtService courtService;
    private final ReservationService reservationService;
    private final UserService userService;

    public HomeController(CourtService courtService, ReservationService reservationService,
                          UserService userService) {
        this.courtService = courtService;
        this.reservationService = reservationService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        User current = userService.currentUser();
        boolean admin = current != null && current.getRole() == User.Role.ADMIN;
        model.addAttribute("admin", admin);
        model.addAttribute("currentUser", current);
        model.addAttribute("today", LocalDate.now());

        if (admin) {
            List<Reservation> all = reservationService.findAll();
            BigDecimal totalRevenue = all.stream()
                    .filter(r -> r.getStatus() == Reservation.Status.ACTIVE && r.getTotalPrice() != null)
                    .map(Reservation::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            model.addAttribute("courts", courtService.findActive());
            model.addAttribute("todayReservations", reservationService.findByDate(LocalDate.now()));
            model.addAttribute("allReservations", all);
            model.addAttribute("totalRevenue", totalRevenue);
        } else {
            List<Reservation> mine = reservationService.findByUser(current);
            model.addAttribute("courts", courtService.findActive());
            model.addAttribute("myReservations", mine);
            model.addAttribute("myUpcoming", mine.stream()
                    .filter(r -> r.getStatus() == Reservation.Status.ACTIVE
                            && !r.getDate().isBefore(LocalDate.now()))
                    .toList());
        }
        return "index";
    }
}
