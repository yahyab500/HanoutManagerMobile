
package controller;

import dto.ResponseDTO;
import entity.User;
import exception.HanoutException;
import service.IUserService;
import service.UserService;
import util.Constants;
import util.JsonParser;
import util.JsonSerializer;

public class UserController {

    private final IUserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    // POST /api/auth/login
    public String login(String body) {
        try {
            String login    = JsonParser.extractValue(body, "login");
            String password = JsonParser.extractValue(body, "motDePasse");
            User user = userService.authentifier(login, password);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Authentification réussie",
                    user
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // GET /api/users
    public String getAll() {
        try {
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Succès",
                    userService.getTousUtilisateurs()
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_500, e.getMessage());
        }
    }

    // POST /api/users
    public String create(String body) {
        try {
            User user = JsonParser.parseUser(body);
            userService.ajouterUtilisateur(user);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_201,
                    "Utilisateur créé avec succès",
                    user
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // PUT /api/users/:id
    public String update(int id, String body) {
        try {
            User user = JsonParser.parseUser(body);
            user.setUser_id(id);
            userService.modifierUtilisateur(user);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Utilisateur modifié avec succès",
                    user
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    // DELETE /api/users/:id
    public String delete(int id) {
        try {
            userService.supprimerUtilisateur(id);
            return JsonSerializer.toJson(new ResponseDTO(
                    Constants.HTTP_200,
                    "Utilisateur supprimé avec succès"
            ));
        } catch (HanoutException e) {
            return error(Constants.HTTP_400, e.getMessage());
        }
    }

    private String error(int status, String message) {
        return JsonSerializer.toJson(new ResponseDTO(status, message));
    }
}