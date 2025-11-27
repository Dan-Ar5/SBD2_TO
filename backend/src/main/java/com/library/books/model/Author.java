package com.library.books.model;

public class Author {
    private long authorId;
    private String firstName;
    private String lastName;
    private String biography;
    private boolean isPrimary;

    // Constructors, getters, and setters
    public Author() {
    }

    public long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(long authorId) {
        this.authorId = authorId;
    }
    public String getFirstName() {
        return firstName;
    }
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBiography() {
        return biography;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }
    public boolean isPrimary() {
        return isPrimary;
    }
    public void setIsPrimary(boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
}