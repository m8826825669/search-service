package com.doctorfinder.search.service.impl;

import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.json.JsonData;
import com.doctorfinder.search.document.DoctorDocument;
import com.doctorfinder.search.dto.DoctorSearchRequest;
import com.doctorfinder.search.dto.DoctorSearchResponse;
import com.doctorfinder.search.dto.SearchResult;
import com.doctorfinder.search.repository.DoctorSearchRepository;
import com.doctorfinder.search.service.DoctorSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DoctorSearchServiceImpl implements DoctorSearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final DoctorSearchRepository doctorSearchRepository;

    // FIX 1: Manual constructor — @RequiredArgsConstructor broken on Java 25
    public DoctorSearchServiceImpl(ElasticsearchOperations elasticsearchOperations,
                                   DoctorSearchRepository doctorSearchRepository) {
        this.elasticsearchOperations = elasticsearchOperations;
        this.doctorSearchRepository = doctorSearchRepository;
    }

    // ─── Primary Search ───────────────────────────────────────────────────────

    @Override
    public SearchResult<DoctorSearchResponse> search(DoctorSearchRequest request) {
        var query = buildSearchQuery(request);
        SearchHits<DoctorDocument> hits = elasticsearchOperations.search(query, DoctorDocument.class);

        List<DoctorSearchResponse> results = hits.stream()
                .map(hit -> toResponse(hit.getContent(), hit.getScore()))
                .collect(Collectors.toList());

        log.info("Search '{}' returned {} results (total: {})",
                request.query(), results.size(), hits.getTotalHits());

        // FIX 2: null-safe page/size
        int page = request.page() != null ? request.page() : 0;
        int size = request.size() != null ? request.size() : 10;

        return new SearchResult<>(results, hits.getTotalHits(), page, size);
    }

    // ─── Autocomplete ─────────────────────────────────────────────────────────

    @Override
    public List<String> suggest(String prefix) {
        if (prefix == null || prefix.length() < 2) return List.of();

        var query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .should(s -> s.matchPhrasePrefix(m -> m
                                .field("name").query(prefix).maxExpansions(5)))
                        .should(s -> s.matchPhrasePrefix(m -> m
                                .field("specialization").query(prefix).maxExpansions(5)))
                        .minimumShouldMatch("1")
                ))
                .withPageable(PageRequest.of(0, 8))
                // FIX 3: correct FetchSourceFilter import used
                .withSourceFilter(FetchSourceFilter.of(b -> b.withIncludes("name", "specialization")))
                .build();

        SearchHits<DoctorDocument> hits = elasticsearchOperations.search(query, DoctorDocument.class);
        List<String> suggestions = new ArrayList<>();

        hits.forEach(hit -> {
            DoctorDocument doc = hit.getContent();
            if (doc.getName() != null && !suggestions.contains(doc.getName())) {
                suggestions.add(doc.getName());
            }
            if (doc.getSpecialization() != null && !suggestions.contains(doc.getSpecialization())) {
                suggestions.add(doc.getSpecialization());
            }
        });

        return suggestions.stream().distinct().limit(8).collect(Collectors.toList());
    }

    // ─── Specialization List ──────────────────────────────────────────────────

    @Override
    public List<String> getAllSpecializations() {
        // FIX 4: Aggregation API changed in Spring Data ES 5.x
        // Use repository-based distinct query instead — simpler and reliable
        var query = NativeQuery.builder()
                .withQuery(q -> q.term(t -> t.field("status").value("ACTIVE")))
                .withPageable(PageRequest.of(0, 1000))
                .withSourceFilter(FetchSourceFilter.of(b -> b.withIncludes("name", "specialization")))
                .build();

        SearchHits<DoctorDocument> hits = elasticsearchOperations.search(query, DoctorDocument.class);

        return hits.stream()
                .map(SearchHit::getContent)
                .map(DoctorDocument::getSpecialization)
                .filter(s -> s != null && !s.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // ─── Index Management ─────────────────────────────────────────────────────

    @Override
    public void indexDoctor(DoctorDocument document) {
        doctorSearchRepository.save(document);
        log.info("Doctor {} indexed in Elasticsearch", document.getDoctorId());
    }

    @Override
    public void removeFromIndex(Long doctorId) {
        doctorSearchRepository.deleteById(String.valueOf(doctorId));
        log.info("Doctor {} removed from Elasticsearch index", doctorId);
    }

    // ─── Query Builder ────────────────────────────────────────────────────────

    private NativeQuery buildSearchQuery(DoctorSearchRequest req) {
        int page = req.page() != null ? req.page() : 0;
        int size = req.size() != null ? req.size() : 10;

        var builder = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> {

                    // Always filter ACTIVE only
                    b.must(m -> m.term(t -> t.field("status").value("ACTIVE")));

                    // Full-text search
                    if (req.query() != null && !req.query().isBlank()) {
                        b.must(must -> must.bool(inner -> inner
                                .should(s -> s.match(m -> m.field("name")
                                        .query(req.query()).boost(3.0f)))
                                .should(s -> s.match(m -> m.field("specialization")
                                        .query(req.query()).boost(2.5f)))
                                .should(s -> s.match(m -> m.field("qualification")
                                        .query(req.query()).boost(1.5f)))
                                .should(s -> s.match(m -> m.field("bio")
                                        .query(req.query()).boost(1.0f)))
                                .minimumShouldMatch("1")
                        ));
                    }

                    // City filter
                    if (req.city() != null && !req.city().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("cities")
                                .value(req.city())));
                    }

                    // Specialization filter
                    if (req.specialization() != null && !req.specialization().isBlank()) {
                        b.filter(f -> f.term(t -> t
                                .field("specialization.keyword")
                                .value(req.specialization())));
                    }

                    // FIX 5: fee range — correct builder chain returning r
                    if (req.minFee() != null || req.maxFee() != null) {
                        b.filter(f -> f.range(r -> {
                            var range = r.field("consultationFee");
                            if (req.minFee() != null) range.gte(JsonData.of(req.minFee()));
                            if (req.maxFee() != null) range.lte(JsonData.of(req.maxFee()));
                            return range;
                        }));
                    }

                    // Min rating filter
                    if (req.minRating() != null) {
                        b.filter(f -> f.range(r -> r
                                .field("rating")
                                .gte(JsonData.of(req.minRating()))));
                    }

                    // Min experience filter
                    if (req.minExperience() != null) {
                        b.filter(f -> f.range(r -> r
                                .field("experienceYears")
                                .gte(JsonData.of(req.minExperience()))));
                    }

                    // Online only filter
                    if (Boolean.TRUE.equals(req.onlineOnly())) {
                        b.filter(f -> f.term(t -> t
                                .field("availableOnline").value(true)));
                    }

                    // Available today filter
                    if (Boolean.TRUE.equals(req.availableToday())) {
                        b.filter(f -> f.term(t -> t
                                .field("availableToday").value(true)));
                    }

                    return b;
                }))
                .withPageable(PageRequest.of(page, size));

        // FIX 6: sort added separately — withSort lambda was causing type issues
        String sortBy = req.sortBy();
        if ("fee_asc".equals(sortBy)) {
            builder.withSort(s -> s.field(f -> f.field("consultationFee").order(SortOrder.Asc)));
        } else if ("fee_desc".equals(sortBy)) {
            builder.withSort(s -> s.field(f -> f.field("consultationFee").order(SortOrder.Desc)));
        } else if ("experience".equals(sortBy)) {
            builder.withSort(s -> s.field(f -> f.field("experienceYears").order(SortOrder.Desc)));
        } else {
            // Default: sort by rating desc
            builder.withSort(s -> s.field(f -> f.field("rating").order(SortOrder.Desc)));
        }

        return builder.build();
    }

    // ─── Response Mapper ──────────────────────────────────────────────────────

    private DoctorSearchResponse toResponse(DoctorDocument doc, float score) {
        return new DoctorSearchResponse(
                doc.getDoctorId(),
                doc.getName(),
                doc.getSpecialization(),
                doc.getSubSpecialization(),      // null if not set — that's fine
                doc.getExperienceYears(),
                doc.getConsultationFee(),
                doc.getOnlineFee(),
                doc.getRating(),
                doc.getTotalReviews(),
                doc.getCities() != null ? doc.getCities() : List.of(),
                doc.getClinicNames() != null ? doc.getClinicNames() : List.of(),
                doc.getProfilePictureUrl(),
                doc.getAvailableOnline(),
                doc.getAvailableToday(),
                (double) score
        );
    }
}