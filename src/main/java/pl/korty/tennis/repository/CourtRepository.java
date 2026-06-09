package pl.korty.tennis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.korty.tennis.entity.Court;

import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findByActiveTrue();
    boolean existsByName(String name);
}
