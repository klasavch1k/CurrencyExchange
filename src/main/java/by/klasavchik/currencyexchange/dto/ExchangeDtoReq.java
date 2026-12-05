package by.klasavchik.currencyexchange.dto;

import java.math.BigDecimal;

public record ExchangeDtoReq(String from, String to, BigDecimal amount) {}
