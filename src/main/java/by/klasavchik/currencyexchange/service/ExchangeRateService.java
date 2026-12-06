package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.utils.CurrencyCodeValidator;

import java.math.BigDecimal;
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
        String baseCode = exchangeRateDto.baseCurrencyCode();
        String targetCode = exchangeRateDto.targetCurrencyCode();
        CurrencyCodeValidator.validate(baseCode);
        CurrencyCodeValidator.validate(targetCode);
        if (baseCode.equals(targetCode)) {
            throw new BadRequestException("base code equals target code");
        }
        ExchangeRate exchangeRate = buildExchangeRate(exchangeRateDto);
        return exchangeRateDao.update(exchangeRate);
    }

    public List<ExchangeRate> findAll(){
        return exchangeRateDao.findAll();
    }

    public ExchangeRate findByCodes(String baseCode, String targetCode) {

        CurrencyCodeValidator.validate(baseCode);
        CurrencyCodeValidator.validate(targetCode);
        if (baseCode.equals(targetCode)) {
            throw new BadRequestException("base code equals target code");
        }
        Optional<ExchangeRate> optionalExchangeRate = exchangeRateDao.findByCodes(baseCode, targetCode);
        if(optionalExchangeRate.isPresent()) {
            return optionalExchangeRate.get();
        }
        throw new ResourceNotFoundException("rate not found");
    }

    public ExchangeRate add(SaveExchangeRateDto exchangeRateDto) {
        String baseCode = exchangeRateDto.baseCurrencyCode();
        String targetCode = exchangeRateDto.targetCurrencyCode();
        CurrencyCodeValidator.validate(baseCode);
        CurrencyCodeValidator.validate(targetCode);
        if (baseCode.equals(targetCode)) {
            throw new BadRequestException("base code equals target code");
        }
        BigDecimal rate = exchangeRateDto.rate();
        if(rate.compareTo(BigDecimal.ZERO)<=0){
            throw new BadRequestException("rate is not positive");
        }
        ExchangeRate exchangeRate = buildExchangeRate(exchangeRateDto);
        return exchangeRateDao.add(exchangeRate);
    }
    private ExchangeRate buildExchangeRate(SaveExchangeRateDto dto) {
        Optional<Currency> optionalBaseCurrency = currencyDao.findByCode(dto.baseCurrencyCode());
        Optional<Currency> optionalTargetCurrency = currencyDao.findByCode(dto.targetCurrencyCode());
        if(optionalBaseCurrency.isEmpty()){
            throw new ResourceNotFoundException(dto.baseCurrencyCode()+" doesn't exist");
        }
        if(optionalTargetCurrency.isEmpty()){
            throw new ResourceNotFoundException(dto.targetCurrencyCode()+" doesn't exist");
        }
        Currency baseCurrency = optionalBaseCurrency.get();
        Currency targetCurrency = optionalTargetCurrency.get();
        BigDecimal rate = dto.rate();
        if(rate.compareTo(BigDecimal.ZERO)<=0){
            throw new BadRequestException("rate is not positive");
        }
        return new ExchangeRate(null, baseCurrency, targetCurrency, rate);
    }
}
