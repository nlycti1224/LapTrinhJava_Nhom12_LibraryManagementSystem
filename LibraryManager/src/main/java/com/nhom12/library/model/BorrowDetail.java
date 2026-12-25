package com.nhom12.library.model;

import java.time.LocalDate;

/**
 * Model ánh xạ bảng dbo.BorrowDetails trong LibraryDB.
 */
public class BorrowDetail {
    private int detailId;
    private int borrowId;
    private int bookId;
    private int quantity;
    private String returnStatus;
    private LocalDate actualReturnDate;

    // Các trường hiển thị kèm từ JOIN dbo.Books
    private String bookCode;
    private String bookTitle;

    public BorrowDetail() {}

    public int getDetailId() { return detailId; }
    public void setDetailId(int detailId) { this.detailId = detailId; }

    public int getBorrowId() { return borrowId; }
    public void setBorrowId(int borrowId) { this.borrowId = borrowId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getReturnStatus() { return returnStatus; }
    public void setReturnStatus(String returnStatus) { this.returnStatus = returnStatus; }

    public LocalDate getActualReturnDate() { return actualReturnDate; }
    public void setActualReturnDate(LocalDate actualReturnDate) { this.actualReturnDate = actualReturnDate; }

    public String getBookCode() { return bookCode; }
    public void setBookCode(String bookCode) { this.bookCode = bookCode; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
}
