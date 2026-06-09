package pl.korty.tennis.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.korty.tennis.entity.Reservation;
import pl.korty.tennis.entity.Reservation.Status;
import pl.korty.tennis.entity.User;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDateOrderByStartTime(LocalDate date);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.court WHERE r.user = :user ORDER BY r.date DESC, r.startTime DESC")
    List<Reservation> findByUserWithCourt(User user);

    List<Reservation> findByCourtIdAndDateOrderByStartTime(Long courtId, LocalDate date);

    List<Reservation> findByStatusOrderByDateDescStartTimeDesc(Status status);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reservation r
        WHERE r.court.id = :courtId
          AND r.date = :date
          AND r.status = 'ACTIVE'
          AND r.startTime < :endTime
          AND r.endTime > :startTime
          AND (:excludeId IS NULL OR r.id <> :excludeId)
        """)
    boolean existsConflict(Long courtId, LocalDate date, LocalTime startTime, LocalTime endTime, Long excludeId);

    @Query("SELECT r FROM Reservation r JOIN FETCH r.court ORDER BY r.date DESC, r.startTime DESC")
    List<Reservation> findAllWithCourt();
}
