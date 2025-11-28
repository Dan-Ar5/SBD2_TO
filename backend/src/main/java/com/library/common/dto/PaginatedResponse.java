package com.library.common.dto;

import java.util.List;

public class PaginatedResponse<T> {
    public List<T> data;
    public Meta meta;

    public PaginatedResponse(List<T> data, int page, int size, long totalElements, String sortBy, String sortDir) {
        this.data = data;
        this.meta = new Meta();
        this.meta.page = page;
        this.meta.size = size;
        this.meta.totalElements = totalElements;
        this.meta.totalPages = (int) Math.ceil((double) totalElements / size);
        this.meta.sortBy = sortBy;
        this.meta.sortDir = sortDir;
    }

    public static class Meta {
        public int page;
        public int size;
        public long totalElements;
        public int totalPages;
        public String sortBy;
        public String sortDir;
    }
}