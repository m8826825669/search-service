package com.doctorfinder.search.kafka;

import com.doctorfinder.search.document.DoctorDocument;
import com.doctorfinder.search.service.DoctorSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
public class DoctorEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(DoctorEventConsumer.class);

    private final DoctorSearchService doctorSearchService;

    // FIX 1: manual constructor — no @RequiredArgsConstructor
    public DoctorEventConsumer(DoctorSearchService doctorSearchService) {
        this.doctorSearchService = doctorSearchService;
    }

    @KafkaListener(topics = "doctor.approved", groupId = "search-service")
    public void onDoctorApproved(Map<String, Object> event) {
        try {
            log.info("Received doctor.approved event: {}", event);
            DoctorDocument doc = mapToDocument(event);
            doc.setStatus("ACTIVE");
            doctorSearchService.indexDoctor(doc);
        } catch (Exception e) {
            log.error("Error processing doctor.approved event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "doctor.updated", groupId = "search-service")
    public void onDoctorUpdated(Map<String, Object> event) {
        try {
            log.info("Received doctor.updated event: {}", event);
            DoctorDocument doc = mapToDocument(event);
            doctorSearchService.indexDoctor(doc);
        } catch (Exception e) {
            log.error("Error processing doctor.updated event: {}", e.getMessage());
        }
    }

    // FIX 2: only use fields that exist in DoctorDocument builder
    private DoctorDocument mapToDocument(Map<String, Object> event) {
        String city = getString(event, "city");
        String clinicName = getString(event, "clinicName");

        DoctorDocument doc = DoctorDocument.builder()
                .doctorId(getString(event, "doctorId"))
                .name(getString(event, "name"))
                .specialization(getString(event, "specialization"))
                .qualification(getString(event, "qualification"))
                .experienceYears(getInt(event, "experienceYears"))
                .consultationFee(getBigDecimal(event, "consultationFee"))
                .onlineFee(getBigDecimal(event, "onlineFee"))
                .status(getString(event, "status"))
                .cities(city != null ? List.of(city) : List.of())
                .clinicNames(clinicName != null ? List.of(clinicName) : List.of())
                .rating(0.0)
                .totalReviews(0)
                .availableOnline(true)
                .availableToday(false)
                .build();

        return doc;
    }

    private String getString(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }

    private Integer getInt(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : Integer.valueOf(v.toString());
    }

    private BigDecimal getBigDecimal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : new BigDecimal(v.toString());
    }
}