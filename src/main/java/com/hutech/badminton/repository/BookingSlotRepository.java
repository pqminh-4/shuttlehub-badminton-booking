package com.hutech.badminton.repository;

import com.hutech.badminton.model.BookingSlot;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface BookingSlotRepository extends JpaRepository<BookingSlot, Long> {

    @EntityGraph(attributePaths = {"booking", "court"})
    @Query("""
            SELECT s FROM BookingSlot s
            WHERE s.bookingDate = :date
              AND s.slotLockKey IS NOT NULL
            ORDER BY s.court.id ASC, s.startHour ASC
            """)
    List<BookingSlot> findActiveSlotsByDate(@Param("date") LocalDate date);

    List<BookingSlot> findByBookingIdInOrderByStartHourAsc(Collection<Long> bookingIds);

    boolean existsBySlotLockKey(String slotLockKey);

    @Query("""
            SELECT COUNT(s) FROM BookingSlot s
            WHERE s.bookingDate = :date
              AND s.slotLockKey IS NOT NULL
            """)
    long countActiveSlotsByDate(@Param("date") LocalDate date);

    @Query("""
            SELECT COUNT(s) FROM BookingSlot s
            WHERE s.bookingDate BETWEEN :startDate AND :endDate
              AND s.slotLockKey IS NOT NULL
            """)
    long countActiveSlotsBetween(@Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);
}
