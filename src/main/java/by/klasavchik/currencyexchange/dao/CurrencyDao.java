package by.klasavchik.currencyexchange.dao;

import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.utils.ConnectionPool;

import java.sql.*;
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
    private static final String CONDITION_BY_CODE = """
             WHERE CODE = ?
            """;
    private static final String INSERT = """
            INSERT INTO currencies(code, full_name, sign)
            VALUES (?,?,?)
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
    public Currency findByCode(String code){
        String selectById = SELECT_ALL_CURRENCIES + CONDITION_BY_CODE;
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(selectById)) {
            preparedStatement.setString(1,code);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return mapCurrency(resultSet);
            }
        } catch (SQLException e) {
            //todo: разобраться с кастомом, и пробросом + не найден код и др. ошибки
            throw new RuntimeException(e);
        }
        return null;
    }
    public Currency add(Currency currency){
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, currency.getCode());
            preparedStatement.setString(2, currency.getFullName());
            preparedStatement.setString(3, currency.getSign());
            preparedStatement.executeUpdate();
            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            generatedKeys.next();
            currency.setId(generatedKeys.getLong(1));
            return currency;
        } catch (SQLException e) {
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
