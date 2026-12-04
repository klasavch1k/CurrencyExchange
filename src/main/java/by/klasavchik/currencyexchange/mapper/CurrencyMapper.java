package by.klasavchik.currencyexchange.mapper;

import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;

public final class CurrencyMapper {
    private CurrencyMapper(){}

    public static Currency toEntity(InsertCurrencyDto currencyDto){
        return new Currency(
                null,
                currencyDto.code(),
                currencyDto.fullName(),
                currencyDto.sign()
        );
    }
}
