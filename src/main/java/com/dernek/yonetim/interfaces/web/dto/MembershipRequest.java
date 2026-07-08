package com.dernek.yonetim.interfaces.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Üyelik ekleme / güncelleme isteği.
 */
public class MembershipRequest {

    @NotNull(message = "Üyeliğe giriş tarihi zorunludur")
    private LocalDate startDate;

    private LocalDate endDate;

    @Size(max = 1000)
    private String notes;

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
