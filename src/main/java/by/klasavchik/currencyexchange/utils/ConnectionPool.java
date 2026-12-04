package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.ConnectionException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public final class ConnectionPool{
    private static final HikariDataSource DATA_SOURCE = new HikariDataSource(
            new HikariConfig("/hikari.properties"));
    private ConnectionPool(){}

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
