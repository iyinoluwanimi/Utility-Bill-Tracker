package com.friendlyNeighbours.data.models;

import com.friendlyNeighbours.exceptions.AppException;

import java.io.Serializable;

public class User implements Serializable {
    private final String name;
    private final String email;
    private final String passwordHash;
    private final UserRole role;

    public User(String name, String email, String passwordHash, UserRole role) {
        if (isBlank(name) || isBlank(email) || isBlank(passwordHash) || role == null) {
            throw new AppException("User details cannot be empty");
        }
        if (!email.contains("@")) {
            throw new AppException("Email is not valid");
        }

        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    private static boolean isBlank(String text) {

        return text == null || text.isBlank();

    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;

    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

}

