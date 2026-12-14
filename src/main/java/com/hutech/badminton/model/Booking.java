package com.hutech.badminton.model;

import com.hutech.badminton.model.enums.BookingStatus;
import com.hutech.badminton.model.enums.PaymentMethod;
import com.hutech.badminton.model.enums.PaymentStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Entity
@Table(name = "bookings", indexes = {
        @Index(name = "idx_bookings_date", columnList = "booking_date"),
        @Index(name = "idx_bookings_status", columnList = "status"),
        @Index(name = "idx_bookings_created", columnList = "created_at")
})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_code", nullable = false, unique = true, length = 30)
    private String bookingCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_phone", nullable = false, length = 20)
    private String customerPhone;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "court_id", nullable = false)
    private Court court;

    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @Column(name = "court_amount", nullable = false, precision = 12, scale = 0)
    private BigDecimal courtAmount = BigDecimal.ZERO;

    @Column(name = "service_amount", nullable = false, precision = 12, scale = 0)
    private BigDecimal serviceAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 0)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @Column(length = 500)
    private String notes;

    @Column(name = "cancel_reason", length = 255)
    private String cancelReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("startHour ASC")
    private List<BookingSlot> slots = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingServiceItem> serviceItems = new ArrayList<>();

    public Booking() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addSlot(BookingSlot slot) {
        slot.setBooking(this);
        this.slots.add(slot);
    }

    public void addServiceItem(BookingServiceItem item) {
        item.setBooking(this);
        this.serviceItems.add(item);
    }

    public String getSlotSummary() {
        if (slots == null || slots.isEmpty()) {
            return "Chưa có khung giờ";
        }
        List<BookingSlot> sorted = slots.stream()
                .sorted(Comparator.comparingInt(BookingSlot::getStartHour))
                .toList();
        List<String> ranges = new ArrayList<>();
        int rangeStart = sorted.get(0).getStartHour();
        int rangeEnd = sorted.get(0).getEndHour();
        for (int i = 1; i < sorted.size(); i++) {
            BookingSlot current = sorted.get(i);
            if (current.getStartHour() == rangeEnd) {
                rangeEnd = current.getEndHour();
            } else {
                ranges.add(String.format("%02d:00–%02d:00", rangeStart, rangeEnd));
                rangeStart = current.getStartHour();
                rangeEnd = current.getEndHour();
            }
        }
        ranges.add(String.format("%02d:00–%02d:00", rangeStart, rangeEnd));
        return String.join(", ", ranges);
    }

    public int getTotalHours() {
        return slots == null ? 0 : slots.size();
    }

    public LocalDateTime getEarliestStartDateTime() {
        if (bookingDate == null || slots == null || slots.isEmpty()) {
            return null;
        }
        int earliestHour = slots.stream()
                .mapToInt(BookingSlot::getStartHour)
                .min()
                .orElse(0);
        return LocalDateTime.of(bookingDate, LocalTime.of(earliestHour, 0));
    }

    public boolean isWalkIn() {
        return this.user == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBookingCode() {
        return bookingCode;
    }

    public void setBookingCode(String bookingCode) {
        this.bookingCode = bookingCode;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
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

    public BigDecimal getCourtAmount() {
        return courtAmount;
    }

    public void setCourtAmount(BigDecimal courtAmount) {
        this.courtAmount = courtAmount;
    }

    public BigDecimal getServiceAmount() {
        return serviceAmount;
    }

    public void setServiceAmount(BigDecimal serviceAmount) {
        this.serviceAmount = serviceAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<BookingSlot> getSlots() {
        return slots;
    }

    public void setSlots(List<BookingSlot> slots) {
        this.slots = slots;
    }

    public List<BookingServiceItem> getServiceItems() {
        return serviceItems;
    }

    public void setServiceItems(List<BookingServiceItem> serviceItems) {
        this.serviceItems = serviceItems;
    }
}
