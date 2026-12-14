package com.hutech.badminton.dto;

import com.hutech.badminton.model.enums.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingCreateForm {

    @NotNull(message = "Vui lòng chọn sân cầu lông")
    private Long courtId;

    @NotNull(message = "Vui lòng chọn ngày đặt sân")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bookingDate;

    @NotEmpty(message = "Vui lòng chọn ít nhất một khung giờ chơi")
    private List<Integer> selectedHours = new ArrayList<>();

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod = PaymentMethod.CASH;

    @Size(max = 100, message = "Tên khách hàng tối đa 100 ký tự")
    private String customerName;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    private String customerPhone;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String notes;

    private boolean paidImmediately = false;

    private Map<Long, Integer> serviceQuantities = new LinkedHashMap<>();

    public Long getCourtId() {
        return courtId;
    }

    public void setCourtId(Long courtId) {
        this.courtId = courtId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public List<Integer> getSelectedHours() {
        return selectedHours;
    }

    public void setSelectedHours(List<Integer> selectedHours) {
        this.selectedHours = selectedHours;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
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

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isPaidImmediately() {
        return paidImmediately;
    }

    public void setPaidImmediately(boolean paidImmediately) {
        this.paidImmediately = paidImmediately;
    }

    public Map<Long, Integer> getServiceQuantities() {
        return serviceQuantities;
    }

    public void setServiceQuantities(Map<Long, Integer> serviceQuantities) {
        this.serviceQuantities = serviceQuantities;
    }
}
