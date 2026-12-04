package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.mapper.CurrencyMapper;

public final class CurrencyService{
    private static final CurrencyService INSTANCE = new CurrencyService();
    private static final CurrencyDao currencyDao = CurrencyDao.getInstance();
    private CurrencyService(){}

    public Currency add(InsertCurrencyDto currencyDto){
        Currency entity = CurrencyMapper.toEntity(currencyDto);
        return currencyDao.add(entity);
    }

    public static CurrencyService getInstance() {
        return INSTANCE;
    }
}
