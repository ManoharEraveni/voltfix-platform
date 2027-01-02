package com.voltfix.dto;

import com.voltfix.entity.BookingStatus;
import com.voltfix.entity.PaymentStatus;
import java.math.BigDecimal;

public class MechanicJobUpdateRequest {
    private BookingStatus status;
    private PaymentStatus paymentStatus;
    private BigDecimal extraPartsCharge = BigDecimal.ZERO;
    private String mechanicNotes;

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public BigDecimal getExtraPartsCharge() { return extraPartsCharge; }
    public void setExtraPartsCharge(BigDecimal extraPartsCharge) { this.extraPartsCharge = extraPartsCharge; }

    public String getMechanicNotes() { return mechanicNotes; }
    public void setMechanicNotes(String mechanicNotes) { this.mechanicNotes = mechanicNotes; }
}
