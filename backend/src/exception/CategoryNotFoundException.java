package exception;

public class CategoryNotFoundException extends HanoutException{
    public CategoryNotFoundException(int id) {
        super("Catégorie introuvable avec l'ID : " + id);
    }

    public CategoryNotFoundException(String message) {
        super(message);
    }
}
