package com.doctorfinder.search.controller;

import com.doctorfinder.search.document.DoctorDocument;
import com.doctorfinder.search.dto.DoctorSearchRequest;
import com.doctorfinder.search.dto.DoctorSearchResponse;
import com.doctorfinder.search.dto.SearchResult;
import com.doctorfinder.search.service.DoctorSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final DoctorSearchService indexService;

    public SearchController(DoctorSearchService indexService) {
        this.indexService = indexService;
    }

    @GetMapping("/doctors")
    public ResponseEntity<SearchResult<DoctorSearchResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) BigDecimal minFee,
            @RequestParam(required = false) BigDecimal maxFee,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Boolean onlineOnly,
            @RequestParam(required = false) Boolean availableToday,
            @RequestParam(required = false, defaultValue = "rating") String sortBy,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {

        // FIX 1: record constructor — all fields in order, no setters
        DoctorSearchRequest req = new DoctorSearchRequest(
                q, city, specialization,
                minFee, maxFee,
                minRating, minExperience,
                onlineOnly, availableToday,
                sortBy, page, size
        );

        return ResponseEntity.ok(indexService.search(req));
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<String>> autocomplete(
            @RequestParam String prefix) {
        // FIX 2: method is suggest() not autocomplete()
        return ResponseEntity.ok(indexService.suggest(prefix));
    }

    @GetMapping("/specializations")
    public ResponseEntity<List<String>> specializations() {
        return ResponseEntity.ok(indexService.getAllSpecializations());
    }

    @PostMapping("/doctors/index")
    public ResponseEntity<Map<String, String>> indexDoctor(
            @RequestBody DoctorDocument doc) {
        indexService.indexDoctor(doc);
        // FIX 3: getDoctorId() not getId()
        return ResponseEntity.ok(Map.of("message", "Doctor indexed: " + doc.getDoctorId()));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "search-service"));
    }
}