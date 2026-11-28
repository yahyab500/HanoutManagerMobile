package exception;

public class ProductNotFoundException extends HanoutException{
    public ProductNotFoundException(int id) {
        super("Produit introuvable avec l'ID : " + id);
    }

    public ProductNotFoundException(String message) {
        super(message);
    }
}
