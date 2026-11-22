package domain.exceptions;

public class ProductNotFoundException extends ProductDomainException {
    public ProductNotFoundException(String message) {
        super(message);
    }
}
