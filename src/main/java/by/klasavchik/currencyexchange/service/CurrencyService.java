package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.utils.CurrencyCodeValidator;

import java.util.List;
import java.util.Optional;

public final class CurrencyService {
    private static final CurrencyService INSTANCE = new CurrencyService();
    private static final CurrencyDao CURRENCY_DAO = CurrencyDao.getInstance();

    private CurrencyService() {
    }

    public List<Currency> findAll() {
        return CURRENCY_DAO.findAll();
    }

    public Currency findByCode(String code) {
        CurrencyCodeValidator.validate(code);
        Optional<Currency> optionalCurrency = CURRENCY_DAO.findByCode(code);
        return optionalCurrency.orElseThrow(
                () -> new ResourceNotFoundException("Currency not found"));
    }

    public Currency add(InsertCurrencyDto currencyDto) {
        CurrencyCodeValidator.validate(currencyDto.code());
        Currency entity = new Currency(
                null,
                currencyDto.code(),
                currencyDto.fullName(),
                currencyDto.sign()
        );
        return CURRENCY_DAO.add(entity);
    }

    public static CurrencyService getInstance() {
        return INSTANCE;
    }
}
