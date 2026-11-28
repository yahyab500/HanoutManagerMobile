package service;

import entity.User;

import java.util.List;

public interface IUserService {
    User authentifier(String login, String password);
    void ajouterUtilisateur(User u);
    User getUtilisateur(int id);
    List<User> getTousUtilisateurs();
    void modifierUtilisateur(User u);
    void supprimerUtilisateur(int id);
}
