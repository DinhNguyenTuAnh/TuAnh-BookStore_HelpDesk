package com.bookstore.helpdesk.model;

public class User {

    private int user_id;
    private String full_name;
    private String username;
    private String email;
    private String phone;
    private String role;

    public User(int user_id, String full_name,
                String username, String email,
                String phone, String role) {

        this.user_id = user_id;
        this.full_name = full_name;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public int getUserId() {
        return user_id;
    }

    public String getFullName() {
        return full_name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }
}