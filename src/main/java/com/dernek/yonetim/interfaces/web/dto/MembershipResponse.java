package com.dernek.yonetim.interfaces.web.dto;

import java.time.LocalDate;

/**
 * Üyelik kaydı cevabı.
 */
public class MembershipResponse {

    private Long membershipId;
    private Long memberId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;

    public MembershipResponse() {}
    public MembershipResponse(Long membershipId, Long memberId, LocalDate startDate, LocalDate endDate, String notes) {
        this.membershipId = membershipId;
        this.memberId = memberId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
    }
    public Long getMembershipId() { return membershipId; }
    public void setMembershipId(Long membershipId) { this.membershipId = membershipId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
