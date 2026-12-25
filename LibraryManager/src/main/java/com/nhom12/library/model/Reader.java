package com.nhom12.library.model;

import java.time.LocalDateTime;

/**
 * Model ánh xạ bảng dbo.Readers trong LibraryDB.
 */
public class Reader {
    private int readerId;
    private String cardCode;
    private String fullName;
    private String gender;
    private String phone;
    private String email;
    private String address;
    private String cardStatus;
    private LocalDateTime createdAt;

    public Reader() {}

    public Reader(int readerId, String cardCode, String fullName, String gender, String phone,
                  String email, String address, String cardStatus, LocalDateTime createdAt) {
        this.readerId = readerId;
        this.cardCode = cardCode;
        this.fullName = fullName;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.cardStatus = cardStatus;
        this.createdAt = createdAt;
    }

    public int getReaderId() { return readerId; }
    public void setReaderId(int readerId) { this.readerId = readerId; }

    public String getCardCode() { return cardCode; }
    public void setCardCode(String cardCode) { this.cardCode = cardCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCardStatus() { return cardStatus; }
    public void setCardStatus(String cardStatus) { this.cardStatus = cardStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return cardCode + " - " + fullName + " [" + cardStatus + "]";
    }
}
