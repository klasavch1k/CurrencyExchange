package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.service.ExchangeRateService;
import by.klasavchik.currencyexchange.utils.RequestParameterValidator;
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
    private static final String BASE_CURRENCY_CODE_PARAM = "baseCurrencyCode";
    private static final String TARGET_CURRENCY_CODE_PARAM = "targetCurrencyCode";
    private static final String RATE_PARAM = "rate";

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRate> exchangeRates = exchangeRateService.findAll();
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), exchangeRates);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestParameterValidator.validate(req, BASE_CURRENCY_CODE_PARAM, TARGET_CURRENCY_CODE_PARAM, RATE_PARAM);
        String baseCurrencyCode = req.getParameter(BASE_CURRENCY_CODE_PARAM);
        String targetCurrencyCode = req.getParameter(TARGET_CURRENCY_CODE_PARAM);
        BigDecimal rate;
        try {
            rate = new BigDecimal(req.getParameter(RATE_PARAM));
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid amount format");
        }
        SaveExchangeRateDto saveExchangeRateDto = new SaveExchangeRateDto(
                baseCurrencyCode,
                targetCurrencyCode,
                rate);
        ExchangeRate exchangeRate = exchangeRateService.add(saveExchangeRateDto);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), exchangeRate);


    }
}
