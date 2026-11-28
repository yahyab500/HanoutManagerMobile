package exception;

public class InsufficientStockException extends HanoutException{
    public InsufficientStockException(String productName, int requested, int available) {
        super("Stock insuffisant pour '" + productName + "' : " +
                "demandé=" + requested + ", disponible=" + available);
    }
}
