package pl.korty.tennis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.repository.CourtRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CourtService — testy jednostkowe")
class CourtServiceTest {

    @Mock
    CourtRepository courtRepository;

    @InjectMocks
    CourtService courtService;

    Court court;

    @BeforeEach
    void setUp() {
        court = new Court();
        court.setId(1L);
        court.setName("Kort 1");
        court.setSurface(Court.Surface.CLAY);
        court.setPricePerHour(new BigDecimal("60.00"));
        court.setActive(true);
    }

    // ── findAll ──────────────────────────────────────────────────

    @Test
    @DisplayName("findAll zwraca wszystkie korty")
    void findAll_returnsAllCourts() {
        when(courtRepository.findAll()).thenReturn(List.of(court));

        List<Court> result = courtService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Kort 1");
    }

    @Test
    @DisplayName("findAll zwraca pustą listę gdy brak kortów")
    void findAll_returnsEmptyList() {
        when(courtRepository.findAll()).thenReturn(List.of());

        assertThat(courtService.findAll()).isEmpty();
    }

    // ── findActive ────────────────────────────────────────────────

    @Test
    @DisplayName("findActive zwraca tylko aktywne korty")
    void findActive_returnsOnlyActiveCourts() {
        when(courtRepository.findByActiveTrue()).thenReturn(List.of(court));

        List<Court> result = courtService.findActive();

        assertThat(result).allMatch(Court::isActive);
    }

    // ── findById ──────────────────────────────────────────────────

    @Test
    @DisplayName("findById zwraca kort gdy istnieje")
    void findById_returnsCourt() {
        when(courtRepository.findById(1L)).thenReturn(Optional.of(court));

        Court result = courtService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Kort 1");
    }

    @Test
    @DisplayName("findById rzuca wyjątek gdy kort nie istnieje")
    void findById_throwsWhenNotFound() {
        when(courtRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courtService.findById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }

    // ── save ──────────────────────────────────────────────────────

    @Test
    @DisplayName("save zapisuje i zwraca kort")
    void save_persistsCourt() {
        when(courtRepository.save(court)).thenReturn(court);

        Court result = courtService.save(court);

        verify(courtRepository).save(court);
        assertThat(result.getName()).isEqualTo("Kort 1");
    }

    // ── toggleActive ──────────────────────────────────────────────

    @Test
    @DisplayName("toggleActive dezaktywuje aktywny kort")
    void toggleActive_deactivatesActiveCourt() {
        when(courtRepository.findById(1L)).thenReturn(Optional.of(court));
        when(courtRepository.save(any())).thenReturn(court);

        courtService.toggleActive(1L);

        assertThat(court.isActive()).isFalse();
        verify(courtRepository).save(court);
    }

    @Test
    @DisplayName("toggleActive aktywuje nieaktywny kort")
    void toggleActive_activatesInactiveCourt() {
        court.setActive(false);
        when(courtRepository.findById(1L)).thenReturn(Optional.of(court));
        when(courtRepository.save(any())).thenReturn(court);

        courtService.toggleActive(1L);

        assertThat(court.isActive()).isTrue();
    }

    // ── delete ────────────────────────────────────────────────────

    @Test
    @DisplayName("delete wywołuje deleteById na repozytorium")
    void delete_callsRepository() {
        courtService.delete(1L);

        verify(courtRepository).deleteById(1L);
    }
}
