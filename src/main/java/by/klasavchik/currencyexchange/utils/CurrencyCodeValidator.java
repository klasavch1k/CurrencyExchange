package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;

import java.util.Locale;
import java.util.regex.Pattern;

public final class CurrencyCodeValidator {
    private static final Pattern PATTERN = Pattern.compile("[A-Z]{3}");
    private static final int CODE_LENGTH = 3;
    private CurrencyCodeValidator(){}
    public static void validate(String code){
        if(code == null){
            throw new BadRequestException("The code can't be null");
        }
        if(code.isBlank()){
            throw new BadRequestException("The code is blank");
        }
        if(code.length() != CODE_LENGTH){
            throw new BadRequestException("The code '%s' must be exactly three characters long".formatted(code));
        }
        if(!code.equals(code.toUpperCase(Locale.ROOT))){
            throw new BadRequestException("The code '%s' must be in uppercase".formatted(code));
        }
        if(!PATTERN.matcher(code).matches()){
            throw new BadRequestException("The code '%s' must consist of three uppercase Latin letters".formatted(code));
        }
    }
}
