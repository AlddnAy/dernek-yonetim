package com.dernek.yonetim.interfaces.web.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;


/**
 * Üye ekleme / güncelleme isteği.
 */
public class MemberRequest {

    @NotBlank(message = "Üye numarası zorunludur")
    @Size(max = 50)
    private String memberNumber;

    @NotBlank(message = "Ad zorunludur")
    @Size(max = 100)
    private String firstName;

    @NotBlank(message = "Soyad zorunludur")
    @Size(max = 100)
    private String lastName;

    @NotBlank(message = "T.C. kimlik no zorunludur")
    @Pattern(regexp = "\\d{11}", message = "T.C. kimlik no 11 rakam olmalıdır")
    private String nationalId;

    @Size(max = 100)
    private String nationality;

    @Size(max = 100)
    private String fatherName;

    @Size(max = 100)
    private String motherName;

    @Size(max = 20)
    private String gender;

    @Size(max = 150)
    private String occupation;

    @Email(message = "Geçerli bir e-posta adresi giriniz")
    @Size(max = 255)
    private String email;

    @Size(max = 500)
    private String address;

    @Size(max = 20)
    private String phoneNumber;

    @Size(max = 200)
    private String decisionInfo;

    private LocalDate birthDate;

    @Size(max = 500)
    private String photoUrl;

    // --- Getters / Setters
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
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getDecisionInfo() { return decisionInfo; }
    public void setDecisionInfo(String decisionInfo) { this.decisionInfo = decisionInfo; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
