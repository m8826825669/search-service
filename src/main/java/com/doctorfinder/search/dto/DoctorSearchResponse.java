package com.doctorfinder.search.dto;

import java.math.BigDecimal;
import java.util.List;

public record DoctorSearchResponse(
    String doctorId,
    String name,
    String specialization,
    String subSpecialization,
    Integer experienceYears,
    BigDecimal consultationFee,
    BigDecimal onlineFee,
    Double rating,
    Integer totalReviews,
    List<String> cities,
    List<String> clinicNames,
    String profilePictureUrl,
    Boolean availableOnline,
    Boolean availableToday,
    Double score
) {}