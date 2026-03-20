package com.banking.model;

import java.time.LocalDate;

public class Customer extends User {

    private String firstName;
    private String lastName;
    private String address;
    private String phone;
    private String email;
    private LocalDate dateOfBirth;
    private String primaryAccountNumber;

    public Customer(
        int customerId,
        String firstName,
        String lastName,
        String address,
        String phone,
        String email,
        LocalDate dateOfBirth
    ) {
        super(customerId, email, null, buildDisplayName(firstName, lastName), "CUSTOMER");
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        setDisplayName(buildDisplayName(firstName, lastName));
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        setDisplayName(buildDisplayName(firstName, lastName));
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        setUsername(email);
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPrimaryAccountNumber() {
        return primaryAccountNumber;
    }

    public void setPrimaryAccountNumber(String primaryAccountNumber) {
        this.primaryAccountNumber = primaryAccountNumber;
    }

    public String getFullName() {
        return buildDisplayName(firstName, lastName);
    }

    private static String buildDisplayName(String firstName, String lastName) {
        return String.format("%s %s", firstName == null ? "" : firstName, lastName == null ? "" : lastName).trim();
    }
}
