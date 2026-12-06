package by.klasavchik.currencyexchange.dao;

import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.ResourceAlreadyExistsException;
import by.klasavchik.currencyexchange.exception.DaoException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.utils.ConnectionPool;
import org.sqlite.SQLiteException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.sqlite.SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE;

public class ExchangeRateDao {
    private static final ExchangeRateDao INSTANCE = new ExchangeRateDao();
    private static final String SELECT_ALL_EXCHANGE_RATE = """
            SELECT
                exchange_rates.id AS exchange_rate_id,
                base.id  AS base_id,
                base.code AS base_code,
                base.full_name AS base_full_name,
                base.sign AS base_sign,
                target.id AS target_id,
                target.code AS target_code,
                target.full_name AS target_full_name,
                target.sign AS target_sign,
                exchange_rates.rate AS rate
            FROM exchange_rates
            JOIN currencies AS base
                ON exchange_rates.base_currency_id = base.id
            JOIN currencies AS target
                ON exchange_rates.target_currency_id = target.id
            """;
    private static final String CONDITION_BY_CODES = """
             WHERE base_code = ? AND target_code = ?
            """;
    private static final String INSERT = """
            INSERT INTO exchange_rates(base_currency_id, target_currency_id, rate)
            VALUES (?,?,?)
            """;
    private static final String UPDATE = """
            UPDATE exchange_rates
            SET rate = ?
            WHERE base_currency_id = ? AND target_currency_id = ?
            RETURNING id
            """;
    private ExchangeRateDao(){}

    public List<ExchangeRate> findAll(){
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_EXCHANGE_RATE)){
            ResultSet resultSet = preparedStatement.executeQuery();
            return mapAllExchangeRateDao(resultSet);
        } catch (SQLException e) {
            throw new DaoException("Database error",e);
        }
    }
    public Optional<ExchangeRate> findByCodes(String baseCurrency, String targetCurrency) {
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_EXCHANGE_RATE + CONDITION_BY_CODES)){
            preparedStatement.setString(1,baseCurrency);
            preparedStatement.setString(2,targetCurrency);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return Optional.of(mapExchangeRate(resultSet));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public ExchangeRate add(ExchangeRate exchangeRate){
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setLong( 1,exchangeRate.getBaseCurrency().getId());
            preparedStatement.setLong( 2,exchangeRate.getTargetCurrency().getId());
            preparedStatement.setBigDecimal( 3,exchangeRate.getRate());
            preparedStatement.executeUpdate();
            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            generatedKeys.next();
            exchangeRate.setId(generatedKeys.getLong(1));
            return exchangeRate;
        } catch (SQLException e) {
            if(e instanceof SQLiteException sqLiteException){
                if(sqLiteException.getResultCode().equals(SQLITE_CONSTRAINT_UNIQUE)){
                    throw new ResourceAlreadyExistsException("rate already exist", e);
                }
            }
            throw new DaoException("Database error", e);        }
    }
    public ExchangeRate update(ExchangeRate exchangeRate) {
        try(Connection connection = ConnectionPool.get();
            PreparedStatement preparedStatement = connection.prepareStatement(UPDATE, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setBigDecimal( 1,exchangeRate.getRate());
            preparedStatement.setLong( 2,exchangeRate.getBaseCurrency().getId());
            preparedStatement.setLong( 3,exchangeRate.getTargetCurrency().getId());
            ResultSet resultSet = preparedStatement.executeQuery();
            if (!resultSet.next()) {
                throw new ResourceNotFoundException("Exchange rate not found");
            }
            exchangeRate.setId(resultSet.getLong("id"));
            return exchangeRate;
        } catch (SQLException e) {
            throw new DaoException("Database Error", e);
        }
    }

    public static ExchangeRateDao getInstance(){
        return INSTANCE;
    }
    private ExchangeRate mapExchangeRate(ResultSet resultSet) throws SQLException {
        Currency baseCurrency = new Currency(
                resultSet.getLong("base_id"),
                resultSet.getString("base_code"),
                resultSet.getString("base_full_name"),
                resultSet.getString("base_sign")
        );
        Currency targetCurrency = new Currency(
                resultSet.getLong("target_id"),
                resultSet.getString("target_code"),
                resultSet.getString("target_full_name"),
                resultSet.getString("target_sign")
        );
        return new ExchangeRate(
                resultSet.getLong("exchange_rate_id"),
                baseCurrency,
                targetCurrency,
                resultSet.getBigDecimal("rate")
        );
    }
    private List<ExchangeRate> mapAllExchangeRateDao(ResultSet resultSet) throws SQLException {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        while (resultSet.next()){
            exchangeRates.add(mapExchangeRate(resultSet));
        }
        return exchangeRates;
    }

}
