package com.library.books.dto.book;

import com.library.common.dto.PaginationRequest;

public class BookFilterRequest extends PaginationRequest {
    public String search;
    public Long categoryId;
    public Boolean availableOnly;
}