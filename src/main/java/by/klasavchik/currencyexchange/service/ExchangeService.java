package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.ExchangeDtoReq;
import by.klasavchik.currencyexchange.dto.ExchangeDtoResp;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

//TODO: подумать над неймингом
public class ExchangeService {
    private static final int RATE_SCALE = 6;
    private static final ExchangeService INSTANCE = new ExchangeService();
    private static final ExchangeRateDao exchangeRateDao = ExchangeRateDao.getInstance();
    private static final CurrencyDao currencyDao = CurrencyDao.getInstance();
    public static ExchangeService getInstance() {
        return INSTANCE;
    }

    public ExchangeDtoResp calculate(ExchangeDtoReq exchangeDtoReq) {
       String from = exchangeDtoReq.from();
       String to = exchangeDtoReq.to();
       BigDecimal amount = exchangeDtoReq.amount();

        BigDecimal rate = findDirectRate(from, to)
                .or(() -> findReverseRate(from, to))
                .or(() -> findCrossRate(from, to))
                .orElseThrow(RuntimeException::new);
        Currency baseCurrency = currencyDao.findByCode(from).get();
        Currency targetCurrency = currencyDao.findByCode(to).get();

        return new ExchangeDtoResp(
                baseCurrency,
                targetCurrency,
                rate,
                amount,
                amount.multiply(rate).setScale(2, RoundingMode.HALF_UP)
        );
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
            return Optional.of(rateToTo.divide(rateFromFrom, RATE_SCALE, RoundingMode.HALF_UP)
            );
        }
        return Optional.empty();
    }

    private ExchangeDtoResp buildExchangeDtoResp(ExchangeRate exchangeRate, BigDecimal rate,BigDecimal amount){
        return  new ExchangeDtoResp(
                exchangeRate.getBaseCurrency(),
                exchangeRate.getTargetCurrency(),
                rate,
                amount,
                amount.multiply(rate)
        );
    }
}
