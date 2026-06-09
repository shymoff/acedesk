package pl.korty.tennis.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.entity.Reservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("ReservationRepository — testy integracyjne")
class ReservationRepositoryTest {

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    CourtRepository courtRepository;

    Court court;
    LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        courtRepository.deleteAll();

        court = new Court();
        court.setName("Kort 1");
        court.setSurface(Court.Surface.CLAY);
        court.setPricePerHour(new BigDecimal("60.00"));
        court.setActive(true);
        courtRepository.save(court);

        tomorrow = LocalDate.now().plusDays(1);
    }

    // ── helpers ───────────────────────────────────────────────────

    private Reservation makeReservation(LocalTime start, LocalTime end, Reservation.Status status) {
        Reservation r = new Reservation();
        r.setCourt(court);
        r.setPlayerName("Jan Kowalski");
        r.setPhone("600123456");
        r.setDate(tomorrow);
        r.setStartTime(start);
        r.setEndTime(end);
        r.setTotalPrice(new BigDecimal("60.00"));
        r.setStatus(status);
        return reservationRepository.save(r);
    }

    // ── findByDateOrderByStartTime ────────────────────────────────

    @Test
    @DisplayName("findByDateOrderByStartTime zwraca rezerwacje dla danej daty w kolejności")
    void findByDate_returnsSortedReservations() {
        makeReservation(LocalTime.of(14, 0), LocalTime.of(15, 0), Reservation.Status.ACTIVE);
        makeReservation(LocalTime.of(10, 0), LocalTime.of(11, 0), Reservation.Status.ACTIVE);

        List<Reservation> result = reservationRepository.findByDateOrderByStartTime(tomorrow);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStartTime()).isEqualTo(LocalTime.of(10, 0));
        assertThat(result.get(1).getStartTime()).isEqualTo(LocalTime.of(14, 0));
    }

    @Test
    @DisplayName("findByDateOrderByStartTime zwraca pusta listę dla dnia bez rezerwacji")
    void findByDate_returnsEmptyForDayWithNoReservations() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(11, 0), Reservation.Status.ACTIVE);

        List<Reservation> result = reservationRepository.findByDateOrderByStartTime(tomorrow.plusDays(10));

        assertThat(result).isEmpty();
    }

    // ── findByStatusOrderByDateDesc ───────────────────────────────

    @Test
    @DisplayName("findByStatus zwraca tylko rezerwacje o podanym statusie")
    void findByStatus_returnsOnlyMatchingStatus() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(11, 0), Reservation.Status.ACTIVE);
        makeReservation(LocalTime.of(12, 0), LocalTime.of(13, 0), Reservation.Status.CANCELLED);

        List<Reservation> active = reservationRepository
                .findByStatusOrderByDateDescStartTimeDesc(Reservation.Status.ACTIVE);

        assertThat(active).hasSize(1);
        assertThat(active.get(0).getStatus()).isEqualTo(Reservation.Status.ACTIVE);
    }

    // ── existsConflict ────────────────────────────────────────────

    @Test
    @DisplayName("existsConflict wykrywa całkowite pokrycie (10-12 koliduje z 10-12)")
    void existsConflict_exactOverlap() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        assertThat(conflict).isTrue();
    }

    @Test
    @DisplayName("existsConflict wykrywa częściowe nakładanie się (11-13 koliduje z 10-12)")
    void existsConflict_partialOverlap() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(11, 0), LocalTime.of(13, 0), null);

        assertThat(conflict).isTrue();
    }

    @Test
    @DisplayName("existsConflict wykrywa rezerwację w środku (10:30-11:30 jest w 10-12)")
    void existsConflict_innerOverlap() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(10, 30), LocalTime.of(11, 30), null);

        assertThat(conflict).isTrue();
    }

    @Test
    @DisplayName("existsConflict nie wykrywa kolizji gdy terminy graniczą (10-12 i 12-14)")
    void existsConflict_adjacentSlots_noConflict() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(12, 0), LocalTime.of(14, 0), null);

        assertThat(conflict).isFalse();
    }

    @Test
    @DisplayName("existsConflict nie wykrywa kolizji gdy terminy są rozdzielone")
    void existsConflict_separateSlots_noConflict() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(11, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(12, 0), LocalTime.of(13, 0), null);

        assertThat(conflict).isFalse();
    }

    @Test
    @DisplayName("existsConflict ignoruje anulowane rezerwacje")
    void existsConflict_ignoresCancelledReservations() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.CANCELLED);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        assertThat(conflict).isFalse();
    }

    @Test
    @DisplayName("existsConflict ignoruje własną rezerwację przy edycji (excludeId)")
    void existsConflict_excludesOwnId() {
        Reservation own = makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                court.getId(), tomorrow,
                LocalTime.of(10, 0), LocalTime.of(12, 0), own.getId());

        assertThat(conflict).isFalse();
    }

    @Test
    @DisplayName("existsConflict nie wykrywa kolizji na innym korcie")
    void existsConflict_differentCourt_noConflict() {
        Court other = new Court();
        other.setName("Kort 2");
        other.setSurface(Court.Surface.HARD);
        other.setPricePerHour(new BigDecimal("50.00"));
        courtRepository.save(other);

        makeReservation(LocalTime.of(10, 0), LocalTime.of(12, 0), Reservation.Status.ACTIVE);

        boolean conflict = reservationRepository.existsConflict(
                other.getId(), tomorrow,
                LocalTime.of(10, 0), LocalTime.of(12, 0), null);

        assertThat(conflict).isFalse();
    }

    // ── findAllWithCourt ──────────────────────────────────────────

    @Test
    @DisplayName("findAllWithCourt zwraca rezerwacje z załadowanym kortem")
    void findAllWithCourt_returnsWithCourtLoaded() {
        makeReservation(LocalTime.of(10, 0), LocalTime.of(11, 0), Reservation.Status.ACTIVE);

        List<Reservation> result = reservationRepository.findAllWithCourt();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCourt()).isNotNull();
        assertThat(result.get(0).getCourt().getName()).isEqualTo("Kort 1");
    }
}
