package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;

import java.util.regex.Pattern;

public final class CurrencyCodeValidator {
    private static final int CODE_LENGTH = 3;
    private CurrencyCodeValidator(){}
    public static void validate(String code){
        Pattern pattern = Pattern.compile("[A-Z]{3}");
        if(!code.equals(code.toUpperCase())){
            throw new BadRequestException("The code must be in uppercase");
        }
        if(code.isBlank()){
            throw new BadRequestException("The code is blank");
        }
        if(code.strip().length() != CODE_LENGTH){
            throw new BadRequestException("The code is incorrect");
        }
        if(!pattern.matcher(code).matches()){
            throw new BadRequestException("The code must consist of three uppercase Latin letters");
        }
    }
}
