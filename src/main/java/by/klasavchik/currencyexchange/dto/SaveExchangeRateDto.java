package by.klasavchik.currencyexchange.dto;

import java.math.BigDecimal;

public record SaveExchangeRateDto(String baseCurrencyCode,
                                  String targetCurrencyCode,
                                  BigDecimal rate) {
}
