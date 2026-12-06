package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.ExchangeDtoReq;
import by.klasavchik.currencyexchange.dto.ExchangeDtoResp;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.servlet.CurrencyConversionServlet;
import by.klasavchik.currencyexchange.utils.CurrencyPairValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class CurrencyConversionService {
    private static final int RATE_SCALE = 6;
    private static final int AMOUNT_SCALE = 2;
    private static final String CROSS_CURRENCY_CODE = "USD";
    private static final CurrencyConversionService INSTANCE = new CurrencyConversionService();
    private static final ExchangeRateDao EXCHANGE_RATE_DAO = ExchangeRateDao.getInstance();
    private static final CurrencyDao CURRENCY_DAO = CurrencyDao.getInstance();

    private CurrencyConversionService(){}
    public static CurrencyConversionService getInstance() {
        return INSTANCE;
    }

    public ExchangeDtoResp calculate(ExchangeDtoReq dto) {
        String from = dto.from();
        String to = dto.to();
        CurrencyPairValidator.validate(from, to);
        BigDecimal amount = dto.amount();
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Amount must not be negative");
        }
        BigDecimal rate = findDirectRate(from, to)
                .or(() -> findReverseRate(from, to))
                .or(() -> findCrossRate(from, to))
                .orElseThrow(() -> new ResourceNotFoundException("The exchange rate for the pair has not been found."));
        Currency baseCurrency = CURRENCY_DAO.findByCode(from).orElseThrow(() ->
                new IllegalStateException("Currency '%s' not found despite existing exchange rate".formatted(from)));
        Currency targetCurrency = CURRENCY_DAO.findByCode(to).orElseThrow(() ->
                new IllegalStateException("Currency '%s' not found despite existing exchange rate".formatted(from)));

        BigDecimal convertedAmount = amount.multiply(rate).setScale(AMOUNT_SCALE, RoundingMode.HALF_UP);
        return new ExchangeDtoResp(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }

    private Optional<BigDecimal> findDirectRate(String from, String to) {
        return EXCHANGE_RATE_DAO.findByCodes(from, to)
                .map(ExchangeRate::getRate);
    }

    private Optional<BigDecimal> findReverseRate(String from, String to) {
        return EXCHANGE_RATE_DAO.findByCodes(to, from)
                .map(exchangeRate -> {
                    BigDecimal rate = exchangeRate.getRate();
                    return BigDecimal.ONE.divide(rate, RATE_SCALE, RoundingMode.HALF_UP);
                });
    }

    private Optional<BigDecimal> findCrossRate(String from, String to) {
        Optional<ExchangeRate> fromExchangeRate = EXCHANGE_RATE_DAO.findByCodes(CROSS_CURRENCY_CODE, from);
        if (fromExchangeRate.isEmpty()) {
            return Optional.empty();
        }
        Optional<ExchangeRate> toExchangeRate = EXCHANGE_RATE_DAO.findByCodes(CROSS_CURRENCY_CODE, to);
        if (toExchangeRate.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal toRate = toExchangeRate.get().getRate();
        BigDecimal fromRate = fromExchangeRate.get().getRate();
        return Optional.of(toRate.divide(fromRate, RATE_SCALE, RoundingMode.HALF_UP));
    }
}
