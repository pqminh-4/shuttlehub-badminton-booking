package com.hutech.badminton.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "booking_slots", indexes = {
        @Index(name = "idx_booking_slots_date_court", columnList = "booking_date, court_id")
})
public class BookingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "court_id", nullable = false)
    private Court court;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "start_hour", nullable = false)
    private int startHour;

    @Column(name = "end_hour", nullable = false)
    private int endHour;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 0)
    private BigDecimal unitPrice;

    @Column(name = "pricing_label", nullable = false, length = 100)
    private String pricingLabel;

    /**
     * Khoa chong dat trung muc CSDL (Anti Double-Booking):
     * - Khi don dang hieu luc: "{courtId}_{yyyy-MM-dd}_{startHour}" (UNIQUE constraint)
     * - Khi don bi CANCELLED: chuyen ve NULL de giai phong khung gio cho khach khac dat lai
     *   nhung van giu nguyen lich su don huy.
     */
    @Column(name = "slot_lock_key", unique = true, length = 64)
    private String slotLockKey;

    public BookingSlot() {
    }

    public BookingSlot(Court court, LocalDate bookingDate, int startHour, BigDecimal unitPrice, String pricingLabel) {
        this.court = court;
        this.bookingDate = bookingDate;
        this.startHour = startHour;
        this.endHour = startHour + 1;
        this.unitPrice = unitPrice;
        this.pricingLabel = pricingLabel;
        this.slotLockKey = buildLockKey(court.getId(), bookingDate, startHour);
    }

    public static String buildLockKey(Long courtId, LocalDate date, int startHour) {
        return String.format("%d_%s_%02d", courtId, date, startHour);
    }

    public void releaseLock() {
        this.slotLockKey = null;
    }

    public String getTimeRangeLabel() {
        return String.format("%02d:00 – %02d:00", startHour, endHour);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Court getCourt() {
        return court;
    }

    public void setCourt(Court court) {
        this.court = court;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public int getStartHour() {
        return startHour;
    }

    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getPricingLabel() {
        return pricingLabel;
    }

    public void setPricingLabel(String pricingLabel) {
        this.pricingLabel = pricingLabel;
    }

    public String getSlotLockKey() {
        return slotLockKey;
    }

    public void setSlotLockKey(String slotLockKey) {
        this.slotLockKey = slotLockKey;
    }
}
