package service;

import dao.IUserDAO;
import dao.UserDAO;
import entity.User;
import exception.AuthentificationException;
import exception.UserNotFoundException;
import exception.ValidationException;

import util.PasswordHasher;
import java.util.List;

public class UserService implements IUserService {

    private final IUserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    @Override
    public User authentifier(String login, String password) {

        if (login == null || login.trim().isEmpty()) {
            throw new ValidationException("Le login ne peut pas être vide");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Le mot de passe ne peut pas être vide");
        }

        User user = userDAO.findByLogin(login);

        if (user == null) {
            throw new AuthentificationException();
        }
        if (!PasswordHasher.check(password, user.getMdp())) {
            throw new AuthentificationException();
        }

        return user;
    }

    @Override
    public void ajouterUtilisateur(User user) {
        if (user.getNom() == null || user.getNom().trim().isEmpty()) {
            throw new ValidationException("Le nom ne peut pas être vide");
        }
        if (user.getPrenom() == null || user.getPrenom().trim().isEmpty()) {
            throw new ValidationException("Le prénom ne peut pas être vide");
        }
        if (user.getLogin() == null || user.getLogin().trim().isEmpty()) {
            throw new ValidationException("Le login ne peut pas être vide");
        }
        if (user.getMdp() == null || user.getMdp().trim().isEmpty()) {
            throw new ValidationException("Le mot de passe ne peut pas être vide");
        }
        if (user.getRole() == null) {
            throw new ValidationException("La fonction ne peut pas être vide");
        }

        // Hachage du mot de passe
        if (user.getMdp() != null) {
            user.setMdp(PasswordHasher.hash(user.getMdp()));
        }

        userDAO.save(user);
    }

    @Override
    public User getUtilisateur(int id) {
        User user = userDAO.findById(id);
        if (user == null) {
            throw new UserNotFoundException("Utilisateur introuvable avec l'ID : " + id);
        }
        return user;
    }

    @Override
    public List<User> getTousUtilisateurs() {
        return userDAO.findAll();
    }

    @Override
    public void modifierUtilisateur(User user) {

        // Vérifier existence
        getUtilisateur(user.getUser_id());

        if (user.getNom() == null || user.getNom().trim().isEmpty()) {
            throw new ValidationException("Le nom ne peut pas être vide");
        }
        if (user.getPrenom() == null || user.getPrenom().trim().isEmpty()) {
            throw new ValidationException("Le prénom ne peut pas être vide");
        }
        if (user.getRole() == null) {
            throw new ValidationException("La fonction ne peut pas être vide");
        }

        // Hachage du mot de passe si modifié
        if (user.getMdp() != null && !user.getMdp().trim().isEmpty()) {
            user.setMdp(PasswordHasher.hash(user.getMdp()));
        }

        userDAO.update(user);
    }

    @Override
    public void supprimerUtilisateur(int id) {

        // Vérifier existence
        getUtilisateur(id);

        userDAO.delete(id);
    }
}