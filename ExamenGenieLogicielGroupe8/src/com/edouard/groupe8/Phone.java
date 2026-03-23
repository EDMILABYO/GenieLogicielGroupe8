package com.edouard.groupe8;

public class Phone {
    private int id;
    private String phoneNumber;
    private String phoneType;
    
    public Phone() {
    }
    
    public Phone(int id, String phoneNumber, String phoneType) {
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.phoneType = phoneType;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getPhoneType() {
        return phoneType;
    }
    
    public void setPhoneType(String phoneType) {
        this.phoneType = phoneType;
    }
    
    @Override
    public String toString() {
        return String.format("Phone: %s (%s)", this.phoneNumber, this.phoneType);
    }
}