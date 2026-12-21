package com.friendlyNeighbours;

public class User {
    private String name;
    private String email;
    private String passwordHash;
    private UserRole role;

    public User(String name, String email, String passwordHash, UserRole role) {

        if (name == null || email == null || passwordHash == null || role == null) {
            throw new IllegalArgumentException("User details cannot be null");
        }

        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }
}