package by.klasavchik.currencyexchange.dto;

import by.klasavchik.currencyexchange.entity.Currency;

import java.math.BigDecimal;

public record ExchangeDtoResp(
        Currency baseCurrency,
        Currency targetCurrency,
        BigDecimal rate,
        BigDecimal amount,
        BigDecimal convertedAmount) {
}
