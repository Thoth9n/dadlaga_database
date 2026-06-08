package com.library.models;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class member {
    private final IntegerProperty id1;
    private final StringProperty surname;
    private final StringProperty name;
    private final IntegerProperty phone;
    private final StringProperty email;
    private final StringProperty date;

    public member(int id1, String surname, String name, int phone, String email, String date) {
        this.id1 = new SimpleIntegerProperty(id1);
        this.surname = new SimpleStringProperty(surname);
        this.name = new SimpleStringProperty(name);
        this.phone = new SimpleIntegerProperty(phone);
        this.email = new SimpleStringProperty(email);
        this.date = new SimpleStringProperty(date);
    }

    public int getId1() {
        return id1.get();
    }
    public IntegerProperty idProperty() {
        return id1;
    }

    public String getSurname() {
        return surname.get();
    }
    public StringProperty surnameProperty() {
        return surname;
    }

    public String getName() {
        return name.get();
    }
    public StringProperty nameProperty() {
        return name;
    }

    public int getPhone() {
        return phone.get();
    }
    public IntegerProperty phoneProperty() {
        return phone;
    }

    public String getEmail() {
        return email.get();
    }
    public StringProperty emailProperty() {
        return email;
    }

    public String getDate() {
        return date.get();
    }
    public StringProperty dateProperty() {
        return date;
    }
}
