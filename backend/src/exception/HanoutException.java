package exception;

public class HanoutException extends RuntimeException{

    public HanoutException(String message) {
        super(message);
    }

    public HanoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
