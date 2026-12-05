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
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRate> exchangeRates = exchangeRateService.findAll();
        String string = objectMapper.writeValueAsString(exchangeRates);
        resp.getWriter().write(string);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SaveExchangeRateDto saveExchangeRateDto = new SaveExchangeRateDto(
                req.getParameter("baseCurrencyCode"),
                req.getParameter("targetCurrencyCode"),
                new BigDecimal(req.getParameter("rate")));
        ExchangeRate exchangeRate = exchangeRateService.add(saveExchangeRateDto);
        String json = objectMapper.writeValueAsString(exchangeRate);
        resp.getWriter().write(json);
    }
}
