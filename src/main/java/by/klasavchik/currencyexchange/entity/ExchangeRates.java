package by.klasavchik.currencyexchange.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExchangeRates {
    private long id;
    //TODO: пока оставил как id, по нужде изменить на сущности!
    private long baseCurrencyId;
    private long targetCurrencyId;
    private BigDecimal rate;
}
