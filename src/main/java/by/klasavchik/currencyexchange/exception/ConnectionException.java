package by.klasavchik.currencyexchange.exception;

public class ConnectionException extends RuntimeException {
    public ConnectionException(String message, Throwable throwable){
        super(message, throwable);
    }
}
