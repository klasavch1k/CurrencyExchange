package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.ExchangeDtoReq;
import by.klasavchik.currencyexchange.dto.ExchangeDtoResp;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.utils.CurrencyCodeValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class CurrencyConversionService {
    private static final int RATE_SCALE = 6;
    private static final CurrencyConversionService INSTANCE = new CurrencyConversionService();
    private static final ExchangeRateDao exchangeRateDao = ExchangeRateDao.getInstance();
    private static final CurrencyDao currencyDao = CurrencyDao.getInstance();
    public static CurrencyConversionService getInstance() {
        return INSTANCE;
    }

    public ExchangeDtoResp calculate(ExchangeDtoReq exchangeDtoReq) {
        String from = exchangeDtoReq.from();
        String to = exchangeDtoReq.to();
        CurrencyCodeValidator.validate(from);
        CurrencyCodeValidator.validate(to);
        BigDecimal amount = exchangeDtoReq.amount();
        if(amount.compareTo(BigDecimal.ZERO) < 0){
            throw new BadRequestException("rate less then zero");
        }
        BigDecimal rate = findDirectRate(from, to)
                .or(() -> findReverseRate(from, to))
                .or(() -> findCrossRate(from, to))
                .orElseThrow(() -> new ResourceNotFoundException("The exchange rate for the pair has not been found."));
        Currency baseCurrency = currencyDao.findByCode(from).orElseThrow();
        Currency targetCurrency = currencyDao.findByCode(to).orElseThrow();

        BigDecimal convertedAmount = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return new ExchangeDtoResp(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }
    private Optional<BigDecimal> findDirectRate(String from, String to){
        return exchangeRateDao.findByCodes(from, to)
                .map(ExchangeRate::getRate);
    }
    private Optional<BigDecimal> findReverseRate(String from, String to){
        return exchangeRateDao.findByCodes(to,from)
                .map(exchangeRate ->{
                    BigDecimal rate = exchangeRate.getRate();
                    return BigDecimal.ONE.divide(rate, RATE_SCALE,RoundingMode.UP);
                });
    }
    private Optional<BigDecimal> findCrossRate(String from, String to){
        Optional<ExchangeRate> rateFrom = exchangeRateDao.findByCodes("USD", from);

        Optional<ExchangeRate> rateTo = exchangeRateDao.findByCodes("USD", to);

        if (rateFrom.isPresent() && rateTo.isPresent()) {
            BigDecimal rateToTo = rateTo.get().getRate();
            BigDecimal rateFromFrom = rateFrom.get().getRate();
            return Optional.of(rateToTo.divide(rateFromFrom, RATE_SCALE, RoundingMode.UP)
            );
        }
        return Optional.empty();
    }
}
