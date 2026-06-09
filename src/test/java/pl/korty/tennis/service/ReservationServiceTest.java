package pl.korty.tennis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReservationService — testy jednostkowe")
class ReservationServiceTest {

    @Mock
    ReservationRepository reservationRepository;

    @Mock
    CourtService courtService;

    @InjectMocks
    ReservationService reservationService;

    Court court;
    Reservation reservation;

    @BeforeEach
    void setUp() {
        court = new Court();
        court.setId(1L);
        court.setName("Kort 1");
        court.setSurface(Court.Surface.CLAY);
        court.setPricePerHour(new BigDecimal("60.00"));
        court.setActive(true);

        reservation = new Reservation();
        reservation.setId(1L);
        reservation.setCourt(court);
        reservation.setPlayerName("Jan Kowalski");
        reservation.setPhone("600123456");
        reservation.setDate(LocalDate.now().plusDays(1));
        reservation.setStartTime(LocalTime.of(10, 0));
        reservation.setEndTime(LocalTime.of(12, 0));
        reservation.setStatus(Reservation.Status.ACTIVE);
    }

    // ── save — poprawna rezerwacja ────────────────────────────────

    @Test
    @DisplayName("save zapisuje rezerwację i oblicza cenę (2h × 60 zł = 120 zł)")
    void save_persistsAndCalculatesPrice() {
        when(courtService.findById(1L)).thenReturn(court);
        when(reservationRepository.existsConflict(any(), any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.save(reservation);

        assertThat(result.getTotalPrice()).isEqualByComparingTo("120.00");
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("save poprawnie oblicza cenę dla 1.5h")
    void save_calculatesPrice_oneAndHalfHour() {
        reservation.setEndTime(LocalTime.of(11, 30));
        when(courtService.findById(1L)).thenReturn(court);
        when(reservationRepository.existsConflict(any(), any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Reservation result = reservationService.save(reservation);

        assertThat(result.getTotalPrice()).isEqualByComparingTo("90.00");
    }

    // ── save — walidacja kolizji ──────────────────────────────────

    @Test
    @DisplayName("save rzuca wyjątek gdy termin jest zajęty")
    void save_throwsOnConflict() {
        when(reservationRepository.existsConflict(any(), any(), any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> reservationService.save(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("zajęty");
    }

    // ── save — walidacja dat i godzin ─────────────────────────────

    @Test
    @DisplayName("save rzuca wyjątek gdy data jest w przeszłości")
    void save_throwsWhenDateInPast() {
        reservation.setDate(LocalDate.now().minusDays(1));

        assertThatThrownBy(() -> reservationService.save(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("przeszłości");
    }

    @Test
    @DisplayName("save rzuca wyjątek gdy koniec jest przed startem")
    void save_throwsWhenEndBeforeStart() {
        reservation.setStartTime(LocalTime.of(12, 0));
        reservation.setEndTime(LocalTime.of(10, 0));

        assertThatThrownBy(() -> reservationService.save(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("późniejsza");
    }

    @Test
    @DisplayName("save rzuca wyjątek gdy start równa się końcowi")
    void save_throwsWhenStartEqualsEnd() {
        reservation.setStartTime(LocalTime.of(10, 0));
        reservation.setEndTime(LocalTime.of(10, 0));

        assertThatThrownBy(() -> reservationService.save(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("późniejsza");
    }

    @Test
    @DisplayName("save akceptuje rezerwację na dziś")
    void save_acceptsReservationForToday() {
        reservation.setDate(LocalDate.now());
        when(courtService.findById(1L)).thenReturn(court);
        when(reservationRepository.existsConflict(any(), any(), any(), any(), any())).thenReturn(false);
        when(reservationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatNoException().isThrownBy(() -> reservationService.save(reservation));
    }

    // ── cancel ────────────────────────────────────────────────────

    @Test
    @DisplayName("cancel ustawia status CANCELLED")
    void cancel_setsStatusCancelled() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any())).thenReturn(reservation);

        reservationService.cancel(1L);

        assertThat(reservation.getStatus()).isEqualTo(Reservation.Status.CANCELLED);
        verify(reservationRepository).save(reservation);
    }

    @Test
    @DisplayName("cancel rzuca wyjątek gdy rezerwacja nie istnieje")
    void cancel_throwsWhenNotFound() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.cancel(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    // ── findAll / findByDate ──────────────────────────────────────

    @Test
    @DisplayName("findAll deleguje do repozytorium")
    void findAll_delegatesToRepository() {
        when(reservationRepository.findAllWithCourt()).thenReturn(List.of(reservation));

        List<Reservation> result = reservationService.findAll();

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("findByDate zwraca rezerwacje dla podanej daty")
    void findByDate_returnsForGivenDate() {
        LocalDate date = LocalDate.now().plusDays(1);
        when(reservationRepository.findByDateOrderByStartTime(date)).thenReturn(List.of(reservation));

        List<Reservation> result = reservationService.findByDate(date);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDate()).isEqualTo(date);
    }
}
