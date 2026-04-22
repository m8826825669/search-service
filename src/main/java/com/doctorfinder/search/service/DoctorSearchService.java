package com.doctorfinder.search.service;

import java.util.List;

import com.doctorfinder.search.document.DoctorDocument;
import com.doctorfinder.search.dto.DoctorSearchRequest;
import com.doctorfinder.search.dto.DoctorSearchResponse;
import com.doctorfinder.search.dto.SearchResult;

public interface DoctorSearchService {

	SearchResult<DoctorSearchResponse> search(DoctorSearchRequest request);
    List<String> suggest(String prefix);
    List<String> getAllSpecializations();
    void indexDoctor(DoctorDocument document);
    void removeFromIndex(Long doctorId);
    
}
