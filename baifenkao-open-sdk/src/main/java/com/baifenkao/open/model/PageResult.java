package com.baifenkao.open.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PageResult<T> {
    private final List<T> items;
    private final long totalCount;
    private final long pageNumber;
    private final long pageSize;
    private final long totalPages;

    @JsonCreator
    public PageResult(@JsonProperty("items") List<T> items,
                      @JsonProperty("totalCount") long totalCount,
                      @JsonProperty("pageNumber") long pageNumber,
                      @JsonProperty("pageSize") long pageSize,
                      @JsonProperty("totalPages") long totalPages) {
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.totalCount = totalCount;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalPages = totalPages;
    }

    public List<T> getItems() {
        return items;
    }

    public long getTotalCount() {
        return totalCount;
    }

    public long getPageNumber() {
        return pageNumber;
    }

    public long getPageSize() {
        return pageSize;
    }

    public long getTotalPages() {
        return totalPages;
    }
}
