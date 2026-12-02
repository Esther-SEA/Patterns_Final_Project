package com.example.finalproject_patterns.models;

public class User {
    private final int accountId;
    private final String fullName;
    private final int age;
    private final Role role;
    private final String email;


    public User(int accountId,String fullName, int age, Role role, String email) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.age = age;
        this.role = role;
        this.email = email;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getFullName() {
        return fullName;
    }

    public int getAge() {
        return age;
    }

    public Role getRole() {
        return role;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAdmin() {return role==Role.ADMIN;}
}
