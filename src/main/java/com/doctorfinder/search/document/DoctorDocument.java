package com.doctorfinder.search.document;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "doctors")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorDocument {

    @Id
    private String doctorId;
    private String name;
    private String specialization;
    private String subSpecialization;
    private String qualification;
    private String bio;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private BigDecimal onlineFee;
    private Double rating;
    private Integer totalReviews;
    private String status;
    private List<String> cities;
    private List<String> clinicNames;
    private Boolean availableOnline;
    private Boolean availableToday;
    private String profilePictureUrl;

    public DoctorDocument() {}

    // All getters
    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public String getSubSpecialization() { return subSpecialization; }
    public String getQualification() { return qualification; }
    public String getBio() { return bio; }
    public Integer getExperienceYears() { return experienceYears; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public BigDecimal getOnlineFee() { return onlineFee; }
    public Double getRating() { return rating; }
    public Integer getTotalReviews() { return totalReviews; }
    public String getStatus() { return status; }
    public List<String> getCities() { return cities; }
    public List<String> getClinicNames() { return clinicNames; }
    public Boolean getAvailableOnline() { return availableOnline; }
    public Boolean getAvailableToday() { return availableToday; }
    public String getProfilePictureUrl() { return profilePictureUrl; }

    // All setters
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public void setName(String name) { this.name = name; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public void setSubSpecialization(String subSpecialization) { this.subSpecialization = subSpecialization; }
    public void setQualification(String qualification) { this.qualification = qualification; }
    public void setBio(String bio) { this.bio = bio; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public void setOnlineFee(BigDecimal onlineFee) { this.onlineFee = onlineFee; }
    public void setRating(Double rating) { this.rating = rating; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }
    public void setStatus(String status) { this.status = status; }
    public void setCities(List<String> cities) { this.cities = cities; }
    public void setClinicNames(List<String> clinicNames) { this.clinicNames = clinicNames; }
    public void setAvailableOnline(Boolean availableOnline) { this.availableOnline = availableOnline; }
    public void setAvailableToday(Boolean availableToday) { this.availableToday = availableToday; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }

    // Builder pattern (manual — replaces @Builder)
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final DoctorDocument doc = new DoctorDocument();
        public Builder doctorId(String v) { doc.doctorId = v; return this; }
        public Builder name(String v) { doc.name = v; return this; }
        public Builder specialization(String v) { doc.specialization = v; return this; }
        public Builder subSpecialization(String v) { doc.subSpecialization = v; return this; }
        public Builder qualification(String v) { doc.qualification = v; return this; }
        public Builder bio(String v) { doc.bio = v; return this; }
        public Builder experienceYears(Integer v) { doc.experienceYears = v; return this; }
        public Builder consultationFee(BigDecimal v) { doc.consultationFee = v; return this; }
        public Builder onlineFee(BigDecimal v) { doc.onlineFee = v; return this; }
        public Builder rating(Double v) { doc.rating = v; return this; }
        public Builder totalReviews(Integer v) { doc.totalReviews = v; return this; }
        public Builder status(String v) { doc.status = v; return this; }
        public Builder cities(List<String> v) { doc.cities = v; return this; }
        public Builder clinicNames(List<String> v) { doc.clinicNames = v; return this; }
        public Builder availableOnline(Boolean v) { doc.availableOnline = v; return this; }
        public Builder availableToday(Boolean v) { doc.availableToday = v; return this; }
        public Builder profilePictureUrl(String v) { doc.profilePictureUrl = v; return this; }
        public DoctorDocument build() { return doc; }
    }
}