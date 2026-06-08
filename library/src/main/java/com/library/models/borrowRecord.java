package com.library.models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class borrowRecord {
    private final IntegerProperty rentalId;
    private final IntegerProperty displayId;
    private final StringProperty memberName;
    private final StringProperty bookTitle;
    private final StringProperty rentDate;
    private final StringProperty returnDate;
    private final StringProperty actualReturnDate;
    private final StringProperty status;

    public borrowRecord(int rentalId, String memberName, String bookTitle,
                        String rentDate, String returnDate, String actualReturnDate, String status) {
        this(rentalId, rentalId, memberName, bookTitle, rentDate, returnDate, actualReturnDate, status);
    }

    public borrowRecord(int rentalId, int displayId, String memberName, String bookTitle,
                        String rentDate, String returnDate, String actualReturnDate, String status) {
        this.rentalId = new SimpleIntegerProperty(rentalId);
        this.displayId = new SimpleIntegerProperty(displayId);
        this.memberName = new SimpleStringProperty(memberName);
        this.bookTitle = new SimpleStringProperty(bookTitle);
        this.rentDate = new SimpleStringProperty(rentDate);
        this.returnDate = new SimpleStringProperty(returnDate);
        this.actualReturnDate = new SimpleStringProperty(actualReturnDate);
        this.status = new SimpleStringProperty(status);
    }

    public int getRentalId() {
        return rentalId.get();
    }

    public IntegerProperty rentalIdProperty() {
        return rentalId;
    }

    public int getDisplayId() {
        return displayId.get();
    }

    public IntegerProperty displayIdProperty() {
        return displayId;
    }

    public String getMemberName() {
        return memberName.get();
    }

    public StringProperty memberNameProperty() {
        return memberName;
    }

    public String getBookTitle() {
        return bookTitle.get();
    }

    public StringProperty bookTitleProperty() {
        return bookTitle;
    }

    public String getRentDate() {
        return rentDate.get();
    }

    public StringProperty rentDateProperty() {
        return rentDate;
    }

    public String getReturnDate() {
        return returnDate.get();
    }

    public StringProperty returnDateProperty() {
        return returnDate;
    }

    public String getActualReturnDate() {
        return actualReturnDate.get();
    }

    public StringProperty actualReturnDateProperty() {
        return actualReturnDate;
    }

    public String getStatus() {
        return status.get();
    }

    public StringProperty statusProperty() {
        return status;
    }
}
