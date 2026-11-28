package exception;

public class CustomerNotFoundException extends HanoutException{
    public CustomerNotFoundException(int id) {
        super("Client introuvable avec l'ID : " + id);
    }

    public CustomerNotFoundException(String message) {
        super(message);
    }
}
