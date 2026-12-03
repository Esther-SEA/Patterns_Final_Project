package com.example.finalproject_patterns.service;

import com.example.finalproject_patterns.models.User;

public final class CurrentSession {

    private static User currentUser;

    private CurrentSession() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}

