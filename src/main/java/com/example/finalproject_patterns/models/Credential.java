package com.example.finalproject_patterns.models;

public class Credential {

    private final int accountId;
    private final String email;
    private final String passwordHash;

    public Credential(int accountId, String email, String passwordHash) {
        this.accountId = accountId;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getAccountId() { return accountId; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}