package by.klasavchik.currencyexchange.dao;

import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.exception.ResourceAlreadyExistsException;
import by.klasavchik.currencyexchange.exception.DaoException;
import by.klasavchik.currencyexchange.utils.ConnectionPool;
import org.sqlite.SQLiteException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.sqlite.SQLiteErrorCode.SQLITE_CONSTRAINT_UNIQUE;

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
             WHERE code = ?
            """;
    private static final String INSERT = """
            INSERT INTO currencies(code, full_name, sign)
            VALUES (?,?,?)
            """;

    private CurrencyDao() {
    }

    public List<Currency> findAll() {
        try (Connection connection = ConnectionPool.get();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_ALL_CURRENCIES)) {

            ResultSet resultSet = preparedStatement.executeQuery();
            return mapAllCurrencies(resultSet);
        } catch (SQLException e) {
            throw new DaoException("Failed to select all currency", e);
        }
    }

    public Optional<Currency> findByCode(String code) {
        String selectByCode = SELECT_ALL_CURRENCIES + CONDITION_BY_CODE;
        try (Connection connection = ConnectionPool.get();
             PreparedStatement preparedStatement = connection.prepareStatement(selectByCode)) {
            preparedStatement.setString(1, code);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return Optional.of(mapCurrency(resultSet));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DaoException("Failed to find currency by code", e);
        }
    }

    public Currency add(Currency currency) {
        try (Connection connection = ConnectionPool.get();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, currency.getCode());
            preparedStatement.setString(2, currency.getFullName());
            preparedStatement.setString(3, currency.getSign());
            preparedStatement.executeUpdate();
            ResultSet generatedKeys = preparedStatement.getGeneratedKeys();
            if (!generatedKeys.next()) {
                throw new DaoException("Failed to retrieve generated currency ID");
            }
            currency.setId(generatedKeys.getLong(1));
            return currency;
        } catch (SQLException e) {
            //такой же кусок кода есть во втором дао, но решил,
            //что здесь выгоднее чутка нарушить DRY.
            if (e instanceof SQLiteException sqLiteException
                    && sqLiteException.getResultCode() == SQLITE_CONSTRAINT_UNIQUE) {
                throw new ResourceAlreadyExistsException("currency already exist", e);

            }
            throw new DaoException("Failed to insert currency", e);
        }
    }

    public static CurrencyDao getInstance() {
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
        while (resultSet.next()) {
            currencies.add(mapCurrency(resultSet));
        }
        return currencies;
    }
}
