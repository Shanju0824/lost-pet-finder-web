package com.lpfinder.model;

public class UserProfile {
    private final String id;
    private final String name;
    private final String phone;
    private final String email;
    private final String city;

    public UserProfile(String id, String name, String phone, String email, String city) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.city = city;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getCity() {
        return city;
    }
}
