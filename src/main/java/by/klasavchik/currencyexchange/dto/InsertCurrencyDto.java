package by.klasavchik.currencyexchange.dto;

import lombok.Value;

public record InsertCurrencyDto(String code, String fullName, String sign) { }
