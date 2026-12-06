package by.klasavchik.currencyexchange.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Value;

public record InsertCurrencyDto(String code, @JsonProperty("name") String fullName, String sign) { }
