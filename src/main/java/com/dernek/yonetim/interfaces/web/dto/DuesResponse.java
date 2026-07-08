package com.dernek.yonetim.interfaces.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Aidat kaydı cevabı.
 */
public class DuesResponse {

    private Long dueId;
    private Long memberId;
    private Integer year;
    private LocalDate receiptDate;
    private Integer sequenceNo;
    private BigDecimal amount;

    public DuesResponse() {}
    public DuesResponse(Long dueId, Long memberId, Integer year, LocalDate receiptDate, Integer sequenceNo, BigDecimal amount) {
        this.dueId = dueId;
        this.memberId = memberId;
        this.year = year;
        this.receiptDate = receiptDate;
        this.sequenceNo = sequenceNo;
        this.amount = amount;
    }
    public Long getDueId() { return dueId; }
    public void setDueId(Long dueId) { this.dueId = dueId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public LocalDate getReceiptDate() { return receiptDate; }
    public void setReceiptDate(LocalDate receiptDate) { this.receiptDate = receiptDate; }
    public Integer getSequenceNo() { return sequenceNo; }
    public void setSequenceNo(Integer sequenceNo) { this.sequenceNo = sequenceNo; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
