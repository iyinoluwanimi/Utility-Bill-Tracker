package com.friendlyNeighbours.dtos.requests;

public class RegisterRequest {
    private final String name;
    private final String email;
    private final String password;
    private final String flatNumber;
    private final int adults;
    private final int children;

    public RegisterRequest(String name, String email, String password,
                           String flatNumber, int adults, int children) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.flatNumber = flatNumber;
        this.adults = adults;
        this.children = children;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public int getAdults() {
        return adults;
    }

    public int getChildren() {
        return children;
    }

}
