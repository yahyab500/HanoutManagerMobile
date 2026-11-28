package exception;

public class InsufficientCreditException extends HanoutException{
    public InsufficientCreditException(String customerName, float amount, float available) {
        super("Crédit insuffisant pour '" + customerName + "' : " +
                "montant=" + amount + " DH, disponible=" + available + " DH");
    }
}
