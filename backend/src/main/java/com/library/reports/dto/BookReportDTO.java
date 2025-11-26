package com.library.reports.dto;

public class BookReportDTO {
    private long bookId;
    private String title;
    private int timesBorrowed;

    public BookReportDTO(long bookId, String title, int timesBorrowed) {
        this.bookId = bookId;
        this.title = title;
        this.timesBorrowed = timesBorrowed;
    }

    public long getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public int getTimesBorrowed() {
        return timesBorrowed;
    }
}
