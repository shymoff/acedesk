package pl.korty.tennis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.entity.Reservation.Status;
import pl.korty.tennis.repository.ReservationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CourtService courtService;

    public ReservationService(ReservationRepository reservationRepository, CourtService courtService) {
        this.reservationRepository = reservationRepository;
        this.courtService = courtService;
    }

    public List<Reservation> findAll() {
        return reservationRepository.findAllWithCourt();
    }

    public List<Reservation> findByDate(LocalDate date) {
        return reservationRepository.findByDateOrderByStartTime(date);
    }

    public List<Reservation> findByUser(pl.korty.tennis.entity.User user) {
        return reservationRepository.findByUserWithCourt(user);
    }

    public List<Reservation> findActive() {
        return reservationRepository.findByStatusOrderByDateDescStartTimeDesc(Status.ACTIVE);
    }

    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rezerwacja o id=" + id + " nie istnieje"));
    }

    @Transactional
    public Reservation save(Reservation reservation) {
        validate(reservation, null);
        Court court = courtService.findById(reservation.getCourt().getId());
        reservation.setCourt(court);
        reservation.setTotalPrice(calculatePrice(court, reservation));
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void cancel(Long id) {
        Reservation r = findById(id);
        r.setStatus(Status.CANCELLED);
        reservationRepository.save(r);
    }

    private void validate(Reservation r, Long excludeId) {
        if (!r.getEndTime().isAfter(r.getStartTime())) {
            throw new IllegalArgumentException("Godzina zakończenia musi być późniejsza niż rozpoczęcia");
        }
        if (r.getDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Nie można rezerwować w przeszłości");
        }
        boolean conflict = reservationRepository.existsConflict(
                r.getCourt().getId(), r.getDate(), r.getStartTime(), r.getEndTime(), excludeId);
        if (conflict) {
            throw new IllegalArgumentException("Wybrany termin jest już zajęty");
        }
    }

    private BigDecimal calculatePrice(Court court, Reservation r) {
        long minutes = ChronoUnit.MINUTES.between(r.getStartTime(), r.getEndTime());
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        return court.getPricePerHour().multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    public List<Reservation> findByCourtAndDate(Long courtId, LocalDate date) {
        return reservationRepository.findByCourtIdAndDateOrderByStartTime(courtId, date);
    }
}
