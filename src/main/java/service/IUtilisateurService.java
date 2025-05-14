package service;

import entite.Utilisateur;

public interface IUtilisateurService {
    boolean signup(Utilisateur utilisateur);
    boolean update(Utilisateur utilisateur);
    Utilisateur login(String email, String motDePasse);
    boolean isSessionActive();
    void logout();
}
