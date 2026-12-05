package by.klasavchik.currencyexchange.service;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.exception.CurrencyNotFoundException;
import by.klasavchik.currencyexchange.mapper.CurrencyMapper;

import java.util.List;
import java.util.Optional;

public final class CurrencyService{
    private static final CurrencyService INSTANCE = new CurrencyService();
    private static final CurrencyDao currencyDao = CurrencyDao.getInstance();
    private CurrencyService(){}

    public List<Currency> findAll(){
        return currencyDao.findAll();
    }
    public Currency findByCode(String code){
        Optional<Currency> optionalCurrency = currencyDao.findByCode(code);
        if(optionalCurrency.isPresent()){
            return optionalCurrency.get();
        }
        throw new CurrencyNotFoundException("Currency not found");
    }
    public Currency add(InsertCurrencyDto currencyDto){
        Currency entity = CurrencyMapper.toEntity(currencyDto);
        return currencyDao.add(entity);
    }

    public static CurrencyService getInstance() {
        return INSTANCE;
    }
}
