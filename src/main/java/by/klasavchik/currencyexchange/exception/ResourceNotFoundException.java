package by.klasavchik.currencyexchange.exception;

public class ResourceNotFoundException extends RuntimeException{
    public ResourceNotFoundException(String message, Throwable throwable){
        super(message,throwable);
    }
    public ResourceNotFoundException(String message){
        super(message);
    }
}
