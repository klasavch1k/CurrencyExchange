package by.klasavchik.currencyexchange.exception;

public class CurrencyNotFoundException extends RuntimeException{
    public CurrencyNotFoundException(String message,Throwable throwable){
        super(message,throwable);
    }
    public CurrencyNotFoundException(String message){
        super(message);
    }
}
