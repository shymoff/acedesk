package pl.korty.tennis.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import pl.korty.tennis.entity.Court;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CourtRepository — testy integracyjne")
class CourtRepositoryTest {

    @Autowired
    CourtRepository courtRepository;

    Court active;
    Court inactive;

    @BeforeEach
    void setUp() {
        courtRepository.deleteAll();

        active = new Court();
        active.setName("Kort Aktywny");
        active.setSurface(Court.Surface.CLAY);
        active.setPricePerHour(new BigDecimal("60.00"));
        active.setActive(true);

        inactive = new Court();
        inactive.setName("Kort Nieaktywny");
        inactive.setSurface(Court.Surface.HARD);
        inactive.setPricePerHour(new BigDecimal("50.00"));
        inactive.setActive(false);

        courtRepository.saveAll(List.of(active, inactive));
    }

    @Test
    @DisplayName("findByActiveTrue zwraca tylko aktywne korty")
    void findByActiveTrue_returnsOnlyActive() {
        List<Court> result = courtRepository.findByActiveTrue();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Kort Aktywny");
    }

    @Test
    @DisplayName("findAll zwraca wszystkie korty (aktywne i nieaktywne)")
    void findAll_returnsAllCourts() {
        assertThat(courtRepository.findAll()).hasSize(2);
    }

    @Test
    @DisplayName("save persystuje kort w bazie")
    void save_persistsCourt() {
        Court court = new Court();
        court.setName("Nowy Kort");
        court.setSurface(Court.Surface.GRASS);
        court.setPricePerHour(new BigDecimal("70.00"));

        Court saved = courtRepository.save(court);

        assertThat(saved.getId()).isNotNull();
        assertThat(courtRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("delete usuwa kort z bazy")
    void delete_removesCourt() {
        Long id = active.getId();
        courtRepository.deleteById(id);

        assertThat(courtRepository.findById(id)).isEmpty();
    }

    @Test
    @DisplayName("existsByName zwraca true gdy kort o tej nazwie istnieje")
    void existsByName_returnsTrueWhenExists() {
        assertThat(courtRepository.existsByName("Kort Aktywny")).isTrue();
    }

    @Test
    @DisplayName("existsByName zwraca false gdy kort o tej nazwie nie istnieje")
    void existsByName_returnsFalseWhenNotExists() {
        assertThat(courtRepository.existsByName("Nieistniejacy Kort")).isFalse();
    }

    @Test
    @DisplayName("update zmienia dane kortu")
    void update_changesCourt() {
        active.setName("Zmieniona Nazwa");
        active.setPricePerHour(new BigDecimal("80.00"));
        courtRepository.save(active);

        Court updated = courtRepository.findById(active.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Zmieniona Nazwa");
        assertThat(updated.getPricePerHour()).isEqualByComparingTo("80.00");
    }
}
