package by.klasavchik.currencyexchange.listner;

import by.klasavchik.currencyexchange.utils.ConnectionPool;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class ConnectionPoolListener implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ConnectionPool.get();
    }
}
