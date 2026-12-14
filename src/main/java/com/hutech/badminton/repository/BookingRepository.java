package com.hutech.badminton.repository;

import com.hutech.badminton.model.Booking;
import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"court", "user"})
    Optional<Booking> findWithCourtAndUserById(Long id);

    @EntityGraph(attributePaths = {"court", "user"})
    Optional<Booking> findByBookingCode(String bookingCode);

    @EntityGraph(attributePaths = {"court", "user"})
    @Query("""
            SELECT b FROM Booking b
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(b.bookingCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(b.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(b.customerPhone) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR b.status = :status)
              AND (:paymentStatus IS NULL OR b.paymentStatus = :paymentStatus)
              AND (:courtId IS NULL OR b.court.id = :courtId)
              AND (:fromDate IS NULL OR b.bookingDate >= :fromDate)
              AND (:toDate IS NULL OR b.bookingDate <= :toDate)
            """)
    Page<Booking> searchBookings(@Param("keyword") String keyword,
                                 @Param("status") BookingStatus status,
                                 @Param("paymentStatus") PaymentStatus paymentStatus,
                                 @Param("courtId") Long courtId,
                                 @Param("fromDate") LocalDate fromDate,
                                 @Param("toDate") LocalDate toDate,
                                 Pageable pageable);

    @EntityGraph(attributePaths = {"court"})
    @Query("""
            SELECT b FROM Booking b
            WHERE b.user.id = :userId
              AND (:status IS NULL OR b.status = :status)
            ORDER BY b.createdAt DESC
            """)
    Page<Booking> findCustomerBookings(@Param("userId") Long userId,
                                       @Param("status") BookingStatus status,
                                       Pageable pageable);

    @EntityGraph(attributePaths = {"court", "user"})
    List<Booking> findByBookingDateAndStatusNotOrderByCreatedAtDesc(LocalDate bookingDate, BookingStatus excludedStatus);

    long countByBookingDateAndStatusNot(LocalDate bookingDate, BookingStatus excludedStatus);

    long countByStatus(BookingStatus status);

    @Query("""
            SELECT COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.paymentStatus = :paidStatus
              AND b.status <> :cancelledStatus
              AND b.bookingDate BETWEEN :startDate AND :endDate
            """)
    BigDecimal sumPaidRevenueBetween(@Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate,
                                     @Param("paidStatus") PaymentStatus paidStatus,
                                     @Param("cancelledStatus") BookingStatus cancelledStatus);

    @Query("""
            SELECT b.bookingDate, COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.paymentStatus = :paidStatus
              AND b.status <> :cancelledStatus
              AND b.bookingDate BETWEEN :startDate AND :endDate
            GROUP BY b.bookingDate
            ORDER BY b.bookingDate ASC
            """)
    List<Object[]> sumDailyRevenueBetween(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate,
                                          @Param("paidStatus") PaymentStatus paidStatus,
                                          @Param("cancelledStatus") BookingStatus cancelledStatus);

    @Query("""
            SELECT b.court.name, COALESCE(SUM(b.totalAmount), 0)
            FROM Booking b
            WHERE b.paymentStatus = :paidStatus
              AND b.status <> :cancelledStatus
              AND b.bookingDate BETWEEN :startDate AND :endDate
            GROUP BY b.court.id, b.court.name
            ORDER BY SUM(b.totalAmount) DESC
            """)
    List<Object[]> sumRevenueByCourtBetween(@Param("startDate") LocalDate startDate,
                                            @Param("endDate") LocalDate endDate,
                                            @Param("paidStatus") PaymentStatus paidStatus,
                                            @Param("cancelledStatus") BookingStatus cancelledStatus);
}
