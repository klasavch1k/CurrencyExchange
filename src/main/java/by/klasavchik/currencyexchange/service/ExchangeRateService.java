package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;

import java.util.List;
import java.util.Optional;

public class ExchangeRateService {
    private static final ExchangeRateService INSTANCE = new ExchangeRateService();
    private static final ExchangeRateDao exchangeRateDao = ExchangeRateDao.getInstance();
    private static final CurrencyDao currencyDao = CurrencyDao.getInstance();
    private ExchangeRateService(){}
    public static ExchangeRateService getInstance(){
        return INSTANCE;
    }

    public ExchangeRate update(SaveExchangeRateDto exchangeRateDto) {
        ExchangeRate exchangeRate = buildExchangeRate(exchangeRateDto);
        return exchangeRateDao.update(exchangeRate);
    }

    public List<ExchangeRate> findAll(){
        return exchangeRateDao.findAll();
    }

    public ExchangeRate findByCodes(String baseCurrency, String targetCurrency) {
        Optional<ExchangeRate> optionalExchangeRate = exchangeRateDao.findByCodes(baseCurrency, targetCurrency);
        if(optionalExchangeRate.isPresent()) {
            return optionalExchangeRate.get();
        }
        //временно
        throw new RuntimeException();
    }

    public ExchangeRate add(SaveExchangeRateDto exchangeRateDto) {
        ExchangeRate exchangeRate = buildExchangeRate(exchangeRateDto);
        return exchangeRateDao.add(exchangeRate);
    }
    private ExchangeRate buildExchangeRate(SaveExchangeRateDto dto) {
        Currency baseCurrency = currencyDao.findByCode(dto.baseCurrencyCode()).get();
        Currency targetCurrency = currencyDao.findByCode(dto.targetCurrencyCode()).get();
        return new ExchangeRate(null, baseCurrency, targetCurrency, dto.rate());
    }
}
