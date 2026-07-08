package com.dernek.yonetim.interfaces.web.dto;

import com.dernek.yonetim.domain.validation.ValidDuesYear;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Aidat ekleme isteği.
 */
public class DuesRequest {

    @NotNull(message = "Yıl zorunludur")
    @Min(value = 1900, message = "Yıl 1900 veya sonrası olmalıdır")
    @ValidDuesYear
    private Integer year;

    private LocalDate receiptDate;
    private Integer sequenceNo;

    @DecimalMin(value = "0", inclusive = true, message = "Aidat tutarı negatif olamaz")
    private BigDecimal amount;

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }
    public Integer getSequenceNo() { return sequenceNo; }
    public void setSequenceNo(Integer sequenceNo) { this.sequenceNo = sequenceNo; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
