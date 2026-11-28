package exception;

public class DataBaseException extends HanoutException{
    public  DataBaseException(String message) {
        super("Erreur base de données : " + message);
    }

    public DataBaseException(String message, Throwable cause) {
        super("Erreur base de données : " + message, cause);
    }
}
