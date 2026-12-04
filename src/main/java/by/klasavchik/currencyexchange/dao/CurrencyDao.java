package by.klasavchik.currencyexchange.dao;

import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.utils.ConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CurrencyDao {
    private static final CurrencyDao INSTANCE = new CurrencyDao();
    private static final String SELECT_ALL_CURRENCIES = """
            SELECT
                id,
                code,
                full_name,
                sign
            FROM currencies
            """;

    private CurrencyDao(){}
    public List<Currency> findAll(){
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_CURRENCIES)) {

            ResultSet resultSet = preparedStatement.executeQuery();
            return mapAllCurrencies(resultSet);
        } catch (SQLException e) {
            //todo: разобраться с кастомом, и пробросом
            throw new RuntimeException(e);
        }
    }

    public static CurrencyDao getInstance(){
        return INSTANCE;
    }
    private Currency mapCurrency(ResultSet resultSet) throws SQLException {
        return new Currency(
                resultSet.getLong("id"),
                resultSet.getString("code"),
                resultSet.getString("full_name"),
                resultSet.getString("sign")
        );
    }
    private List<Currency> mapAllCurrencies(ResultSet resultSet) throws SQLException {
        List<Currency> currencies = new ArrayList<>();
        while (resultSet.next()){
            currencies.add(mapCurrency(resultSet));
        }
        return currencies;
    }
}
