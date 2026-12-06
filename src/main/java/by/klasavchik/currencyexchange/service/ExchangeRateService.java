package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dao.ExchangeRateDao;
import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.utils.CurrencyPairValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ExchangeRateService {
    private static final ExchangeRateService INSTANCE = new ExchangeRateService();
    private static final ExchangeRateDao EXCHANGE_RATE_DAO = ExchangeRateDao.getInstance();
    private static final CurrencyDao CURRENCY_DAO = CurrencyDao.getInstance();

    private ExchangeRateService() {
    }

    public static ExchangeRateService getInstance() {
        return INSTANCE;
    }

    public ExchangeRate update(SaveExchangeRateDto dto) {
        CurrencyPairValidator.validate(dto.baseCurrencyCode(),
                dto.targetCurrencyCode());
        ExchangeRate exchangeRate = buildExchangeRate(dto);
        return EXCHANGE_RATE_DAO.update(exchangeRate);
    }

    public List<ExchangeRate> findAll() {
        return EXCHANGE_RATE_DAO.findAll();
    }

    public ExchangeRate findByCodes(String baseCode, String targetCode) {
        CurrencyPairValidator.validate(baseCode, targetCode);
        Optional<ExchangeRate> optionalExchangeRate = EXCHANGE_RATE_DAO.findByCodes(baseCode, targetCode);
        return optionalExchangeRate.orElseThrow(() -> new ResourceNotFoundException("rate not found"));
    }

    public ExchangeRate add(SaveExchangeRateDto dto) {
        CurrencyPairValidator.validate(dto.baseCurrencyCode(),
                dto.targetCurrencyCode());

        ExchangeRate exchangeRate = buildExchangeRate(dto);
        return EXCHANGE_RATE_DAO.add(exchangeRate);
    }

    private ExchangeRate buildExchangeRate(SaveExchangeRateDto dto) {
        if (dto.rate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("rate is not positive");
        }
        Currency baseCurrency = findRequiredCurrency(dto.baseCurrencyCode());
        Currency targetCurrency = findRequiredCurrency(dto.targetCurrencyCode());
        return new ExchangeRate(null, baseCurrency, targetCurrency, dto.rate());
    }

    private Currency findRequiredCurrency(String code) {
        return CURRENCY_DAO.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(code + " doesn't exist"));
    }
}
