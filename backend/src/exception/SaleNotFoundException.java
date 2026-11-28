package exception;

public class SaleNotFoundException extends HanoutException{
    public SaleNotFoundException(int id) {
        super("Vente introuvable avec l'ID : " + id);
    }

    public SaleNotFoundException(String message) {
        super(message);}
}
