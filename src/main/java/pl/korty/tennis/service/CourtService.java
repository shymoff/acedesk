package pl.korty.tennis.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.korty.tennis.entity.Court;
import pl.korty.tennis.repository.CourtRepository;

import java.util.List;

@Service
public class CourtService {

    private final CourtRepository courtRepository;

    public CourtService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    public List<Court> findAll() {
        return courtRepository.findAll();
    }

    public List<Court> findActive() {
        return courtRepository.findByActiveTrue();
    }

    public Court findById(Long id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Kort o id=" + id + " nie istnieje"));
    }

    @Transactional
    public Court save(Court court) {
        return courtRepository.save(court);
    }

    @Transactional
    public void toggleActive(Long id) {
        Court court = findById(id);
        court.setActive(!court.isActive());
        courtRepository.save(court);
    }

    @Transactional
    public void delete(Long id) {
        courtRepository.deleteById(id);
    }
}
