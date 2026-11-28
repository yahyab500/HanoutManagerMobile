package exception;

public class AuthentificationException extends HanoutException{
    public AuthentificationException() {
        super("Login ou mot de passe incorrect");
    }

    public AuthentificationException(String message) {
        super(message);
    }
}
