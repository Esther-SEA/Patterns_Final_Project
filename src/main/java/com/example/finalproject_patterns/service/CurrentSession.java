package com.example.finalproject_patterns.service;

import com.example.finalproject_patterns.exception.ServiceException;
import com.example.finalproject_patterns.models.User;

public final class CurrentSession {

    // 1. The one and only instance, created once when the class loads
    private static final CurrentSession INSTANCE = new CurrentSession();

    // Not static anymore: it belongs to that one instance
    private static User currentUser;

    // 2. Private constructor: no other class can do "new CurrentSession()"
    private CurrentSession() {
    }

    // 3. The only way to get the session
    public static CurrentSession getInstance() {
        return INSTANCE;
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

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /** Returns the logged-in user, or refuses if nobody is logged in. */
    public User requireLogin() {
        if (currentUser == null) {
            throw new ServiceException("error.loginRequired");
        }
        return currentUser;
    }

    /** Refuses the action unless an administrator is logged in. Used by the services. */
    public User requireAdmin() {
        User user = requireLogin();
        if (!user.isAdmin()) {
            throw new ServiceException("error.adminRequired");
        }
        return user;
    }
}

