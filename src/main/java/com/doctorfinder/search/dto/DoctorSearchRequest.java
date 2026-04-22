package com.doctorfinder.search.dto;

import java.math.BigDecimal;

public record DoctorSearchRequest(
    String query,
    String city,
    String specialization,
    BigDecimal minFee,
    BigDecimal maxFee,
    Double minRating,
    Integer minExperience,
    Boolean onlineOnly,
    Boolean availableToday,
    String sortBy,
    Integer page,
    Integer size
) {}