package com.dernek.yonetim.domain.entity;

import com.dernek.yonetim.domain.validation.ValidDuesYear;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Aidat kayıtları – döküman 2.3
 * Tablo: dues
 * İş kuralları: yıl 1900–günümüz yılı arası (yıla göre otomatik güncellenir); tutar negatif olmamalı.
 */
@Entity
@Table(name = "dues")
public class Dues {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "due_id")
    private Long dueId;

    @NotNull(message = "Üye zorunludur")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @NotNull(message = "Yıl zorunludur")
    @Min(value = 1900, message = "Yıl 1900 veya sonrası olmalıdır")
    @ValidDuesYear
    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "receipt_date")
    private LocalDate receiptDate;

    @Column(name = "sequence_no")
    private Integer sequenceNo;

    @DecimalMin(value = "0", inclusive = true, message = "Aidat tutarı negatif olamaz")
    @Column(name = "amount", precision = 12, scale = 2)
    private BigDecimal amount;

    /**
     * Domain kuralı: Tutar doluysa sıfır veya pozitif olmalı (validasyon annotation ile desteklenir).
     */
    public boolean isAmountValid() {
        return amount == null || amount.compareTo(BigDecimal.ZERO) >= 0;
    }

    public Dues() {
    }

    public Long getDueId() {
        return dueId;
    }

    public void setDueId(Long dueId) {
        this.dueId = dueId;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public LocalDate getReceiptDate() {
        return receiptDate;
    }

    public void setReceiptDate(LocalDate receiptDate) {
        this.receiptDate = receiptDate;
    }

    public Integer getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(Integer sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
