package by.klasavchik.currencyexchange.exception;

public class CurrencyAlreadyExistsException extends RuntimeException{
    public CurrencyAlreadyExistsException(String message,Throwable throwable){
        super(message,throwable);
    }
    public CurrencyAlreadyExistsException(String message){
        super(message);
    }
}
