package exception;

public class UserNotFoundException extends HanoutException{

    public UserNotFoundException(int id) {
        super("Utilisateur introuvable avec l'ID : " + id);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}
