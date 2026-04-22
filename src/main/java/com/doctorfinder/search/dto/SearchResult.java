package com.doctorfinder.search.dto;

import java.util.List;

public class SearchResult<T> {
    private List<T> results;
    private long total;
    private int page;
    private int size;

    public SearchResult(List<T> results, long total, int page, int size) {
        this.results = results;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getResults() { return results; }
    public long getTotal() { return total; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public int getTotalPages() { return size > 0 ? (int) Math.ceil((double) total / size) : 0; }
}