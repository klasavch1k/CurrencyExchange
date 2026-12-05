package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.service.ExchangeRateService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet{
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String baseCurrency = req.getPathInfo().substring(1, 4);
        String targetCurrency = req.getPathInfo().substring(4);
        ExchangeRate exchangeRate = exchangeRateService.findByCodes(baseCurrency, targetCurrency);
        String json = objectMapper.writeValueAsString(exchangeRate);
        resp.getWriter().write(json);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String baseCode = req.getPathInfo().substring(1, 4);
        String targetCode = req.getPathInfo().substring(4);
        String rate = req.getParameter("rate");
        SaveExchangeRateDto exchangeRateDto = new SaveExchangeRateDto(
                baseCode,
                targetCode,
                new BigDecimal(rate));
        String json = objectMapper.writeValueAsString(exchangeRateService.update(exchangeRateDto));
        resp.getWriter().write(json);
    }
}
