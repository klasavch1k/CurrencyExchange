package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;

import java.util.Objects;

public final class CurrencyPairValidator {
    private CurrencyPairValidator(){}
    public static void validate(String baseCode, String targetCode){
        CurrencyCodeValidator.validate(baseCode);
        CurrencyCodeValidator.validate(targetCode);
        if (baseCode.equals(targetCode)) {
            throw new BadRequestException("base code equals target code");
        }
    }
}
