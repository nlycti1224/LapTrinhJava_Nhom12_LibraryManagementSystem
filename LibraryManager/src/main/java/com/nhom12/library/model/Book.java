package com.nhom12.library.model;

/**
 * Model ánh xạ bảng dbo.Books trong LibraryDB.
 */
public class Book {
    private int bookId;
    private String bookCode;
    private String title;
    private int categoryId;
    private int authorId;
    private String publisher;
    private int publishYear;
    private int totalQty;
    private int availableQty;
    private String location;
    private String status;
    private String categoryName;
    private String authorName;

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public Book() {}

    public Book(int bookId, String bookCode, String title, int categoryId, int authorId,
                String publisher, int publishYear, int totalQty, int availableQty,
                String location, String status) {
        this.bookId = bookId;
        this.bookCode = bookCode;
        this.title = title;
        this.categoryId = categoryId;
        this.authorId = authorId;
        this.publisher = publisher;
        this.publishYear = publishYear;
        this.totalQty = totalQty;
        this.availableQty = availableQty;
        this.location = location;
        this.status = status;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBookCode() { return bookCode; }
    public void setBookCode(String bookCode) { this.bookCode = bookCode; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getAuthorId() { return authorId; }
    public void setAuthorId(int authorId) { this.authorId = authorId; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public int getPublishYear() { return publishYear; }
    public void setPublishYear(int publishYear) { this.publishYear = publishYear; }

    public int getTotalQty() { return totalQty; }
    public void setTotalQty(int totalQty) { this.totalQty = totalQty; }

    public int getAvailableQty() { return availableQty; }
    public void setAvailableQty(int availableQty) { this.availableQty = availableQty; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return bookCode + " - " + title + " (Còn: " + availableQty + ")";
    }
}
