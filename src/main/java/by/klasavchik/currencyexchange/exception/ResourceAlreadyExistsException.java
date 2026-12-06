package by.klasavchik.currencyexchange.exception;

public class ResourceAlreadyExistsException extends RuntimeException{
    public ResourceAlreadyExistsException(String message, Throwable throwable){
        super(message,throwable);
    }
    public ResourceAlreadyExistsException(String message){
        super(message);
    }
}
