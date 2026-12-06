package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;

import java.math.BigDecimal;

public final class BigDecimalParser {
    private BigDecimalParser (){}

    public static BigDecimal parse(String value){
        try {
            return new BigDecimal(value);
        }catch (NumberFormatException e) {
            throw new BadRequestException("Invalid decimal format: " + value );
        }
    }
}
