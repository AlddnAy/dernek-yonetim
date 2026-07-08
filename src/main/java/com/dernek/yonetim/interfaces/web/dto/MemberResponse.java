package com.dernek.yonetim.interfaces.web.dto;

import java.time.LocalDate;

/**
 * Üye detay cevabı.
 */
public class MemberResponse {

    private Long memberId;
    private String memberNumber;
    private String firstName;
    private String lastName;
    private String nationalId;
    private String nationality;
    private String fatherName;
    private String motherName;
    private String gender;
    private String occupation;
    private String email;
    private String phoneNumber;
    private String decisionInfo;
    private LocalDate birthDate;
    private String address;
    private String photoUrl;

    public MemberResponse() {}
    public MemberResponse(Long memberId, String memberNumber, String firstName, String lastName, String nationalId,
                          String nationality, String fatherName, String motherName, String gender,
                          String occupation, String email, String phoneNumber, String decisionInfo,
                          LocalDate birthDate, String address, String photoUrl) {
        this.memberId = memberId;
        this.memberNumber = memberNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.nationalId = nationalId;
        this.nationality = nationality;
        this.fatherName = fatherName;
        this.motherName = motherName;
        this.gender = gender;
        this.occupation = occupation;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.decisionInfo = decisionInfo;
        this.birthDate = birthDate;
        this.address = address;
        this.photoUrl = photoUrl;
    }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getMemberNumber() { return memberNumber; }
    public void setMemberNumber(String memberNumber) { this.memberNumber = memberNumber; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getDecisionInfo() { return decisionInfo; }
    public void setDecisionInfo(String decisionInfo) { this.decisionInfo = decisionInfo; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
