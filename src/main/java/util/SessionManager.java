package util;

import entite.Utilisateur;

public class SessionManager {
    private static Utilisateur currentUser;
    public static void setCurrentUser(Utilisateur utilisateur) {
        currentUser = utilisateur;
    }

    public static void login(Utilisateur utilisateur) {
        currentUser = utilisateur;
    }

    public static void logout() {
        currentUser = null;
    }

    public static Utilisateur getCurrentUser() {
        return currentUser;
    }

    public static boolean isSessionActive() {
        return currentUser != null;
    }
    public static void clearSession() {
        currentUser = null;
    }
}
