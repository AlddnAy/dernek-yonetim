package com.dernek.yonetim.interfaces.web.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rapor özeti: toplam üye, aktif üyelik sayısı, aidat toplamı, yıla göre aidat.
 */
public class ReportSummaryResponse {

    private long totalMembers;
    private long activeMemberships;
    private BigDecimal totalDuesAmount;
    private List<DuesByYearItem> duesByYear;

    public ReportSummaryResponse() {}

    public ReportSummaryResponse(long totalMembers, long activeMemberships, BigDecimal totalDuesAmount, List<DuesByYearItem> duesByYear) {
        this.totalMembers = totalMembers;
        this.activeMemberships = activeMemberships;
        this.totalDuesAmount = totalDuesAmount != null ? totalDuesAmount : BigDecimal.ZERO;
        this.duesByYear = duesByYear;
    }

    public long getTotalMembers() { return totalMembers; }
    public void setTotalMembers(long totalMembers) { this.totalMembers = totalMembers; }
    public long getActiveMemberships() { return activeMemberships; }
    public void setActiveMemberships(long activeMemberships) { this.activeMemberships = activeMemberships; }
    public BigDecimal getTotalDuesAmount() { return totalDuesAmount; }
    public void setTotalDuesAmount(BigDecimal totalDuesAmount) { this.totalDuesAmount = totalDuesAmount; }
    public List<DuesByYearItem> getDuesByYear() { return duesByYear; }
    public void setDuesByYear(List<DuesByYearItem> duesByYear) { this.duesByYear = duesByYear; }

    public static class DuesByYearItem {
        private int year;
        private long count;
        private BigDecimal totalAmount;

        public DuesByYearItem() {}
        public DuesByYearItem(int year, long count, BigDecimal totalAmount) {
            this.year = year;
            this.count = count;
            this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        }
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        public long getCount() { return count; }
        public void setCount(long count) { this.count = count; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    }
}
