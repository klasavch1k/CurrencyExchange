package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.ConnectionException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public final class ConnectionPool{
    private static final HikariDataSource DATA_SOURCE = createDataSource();
    private ConnectionPool(){}

    private static HikariDataSource createDataSource(){
        HikariConfig config = new HikariConfig("/hikari.properties");
        //не знаю на сколько работа с переменными окружения хорошая идя
        String dbPath = System.getenv("DB_PATH");
        if (dbPath == null || dbPath.isBlank()) {
            throw new IllegalStateException("DB_PATH is not configured");
        }

        config.setJdbcUrl("jdbc:sqlite:" + dbPath);

        return new HikariDataSource(config);
    }

    public static Connection get(){
        try {
            return DATA_SOURCE.getConnection();
        } catch (SQLException e) {
            throw new ConnectionException("problems with establishing a connection", e);
        }
    }
    public static void close(){
        DATA_SOURCE.close();
    }
}
