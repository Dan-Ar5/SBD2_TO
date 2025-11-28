package com.library.common.dto;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class PaginationRequest {
    public static final int DEFAULT_PAGE = 1;
    public static final int DEFAULT_SIZE = 10;
    public static final String DEFAULT_SORT_BY = "id";
    public static final String DEFAULT_SORT_DIR = "ASC";

    public int page = DEFAULT_PAGE;
    public int size = DEFAULT_SIZE;
    public String sortBy = DEFAULT_SORT_BY;
    public String sortDir = DEFAULT_SORT_DIR;

    public PaginationRequest() {
    }

    public PaginationRequest(int page, int size, String sortBy, String sortDir) {
        this.page = page;
        this.size = size;
        this.sortBy = sortBy;
        this.sortDir = sortDir;
    }

    public int getOffset() {
        return (Math.max(1, page) - 1) * size;
    }

    public static PaginationRequest fromQuery(String query) {
        PaginationRequest req = new PaginationRequest();
        if (query == null || query.isEmpty())
            return req;

        Map<String, String> params = new HashMap<>();
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] idx = pair.split("=");
            if (idx.length == 2) {
                try {
                    String key = URLDecoder.decode(idx[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(idx[1], StandardCharsets.UTF_8);
                    params.put(key, value);
                } catch (Exception ignored) {
                }
            }
        }

        if (params.containsKey("page")) {
            try {
                req.page = Math.max(1, Integer.parseInt(params.get("page")));
            } catch (NumberFormatException e) {
            }
        }
        if (params.containsKey("size")) {
            try {
                req.size = Math.max(1, Integer.parseInt(params.get("size")));
            } catch (NumberFormatException e) {
            }
        }
        if (params.containsKey("sortBy")) {
            req.sortBy = params.get("sortBy");
        }
        if (params.containsKey("sortDir")) {
            String dir = params.get("sortDir");
            if ("ASC".equalsIgnoreCase(dir) || "DESC".equalsIgnoreCase(dir)) {
                req.sortDir = dir.toUpperCase();
            }
        }

        return req;
    }
}