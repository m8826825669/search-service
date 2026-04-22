package com.doctorfinder.search.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.doctorfinder.search.document.DoctorDocument;

public interface DoctorSearchRepository extends ElasticsearchRepository<DoctorDocument, String> {

}
