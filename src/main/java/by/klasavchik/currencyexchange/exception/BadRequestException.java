package by.klasavchik.currencyexchange.exception;

public class BadRequestException extends RuntimeException{
    public BadRequestException(String message,Throwable throwable){
        super(message,throwable);
    }
    public BadRequestException(String message){
        super(message);
    }
}
