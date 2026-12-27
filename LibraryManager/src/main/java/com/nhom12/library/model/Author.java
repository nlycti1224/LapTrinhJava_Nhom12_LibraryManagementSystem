package com.nhom12.library.model;

public class Author {
    private final int authorId;
    private final String authorName;

    public Author(int authorId, String authorName) {
        this.authorId = authorId;
        this.authorName = authorName;
    }

    public int getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }

    @Override
    public String toString() { return authorName; }
}
