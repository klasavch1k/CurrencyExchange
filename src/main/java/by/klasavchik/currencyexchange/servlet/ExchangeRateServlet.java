package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.SaveExchangeRateDto;
import by.klasavchik.currencyexchange.entity.ExchangeRate;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.service.ExchangeRateService;
import by.klasavchik.currencyexchange.utils.BigDecimalParser;
import by.klasavchik.currencyexchange.utils.RequestParameterValidator;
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
    private static final int CURRENCY_CODE_LENGTH = 3;
    private static final int PATH_LENGTH = 1 + 2 * CURRENCY_CODE_LENGTH;
    private static final String RATE_PARAM = "rate";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final ExchangeRateService EXCHANGE_RATE_SERVICE = ExchangeRateService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrencyPair currencyPair = parseCurrencyPair(req.getPathInfo());
        ExchangeRate exchangeRate = EXCHANGE_RATE_SERVICE.findByCodes(currencyPair.baseCode(), currencyPair.targetCode());
        resp.setStatus(HttpServletResponse.SC_OK);
        OBJECT_MAPPER.writeValue(resp.getWriter(), exchangeRate);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CurrencyPair currencyPair = parseCurrencyPair(req.getPathInfo());
        RequestParameterValidator.validate(req,RATE_PARAM);
        BigDecimal rate = BigDecimalParser.parse(req.getParameter(RATE_PARAM));

        SaveExchangeRateDto exchangeRateDto = new SaveExchangeRateDto(
                currencyPair.baseCode(),
                currencyPair.targetCode(),
                rate);
        ExchangeRate updatedExchangeRate = EXCHANGE_RATE_SERVICE.update(exchangeRateDto);
        resp.setStatus(HttpServletResponse.SC_OK);
        OBJECT_MAPPER.writeValue(resp.getWriter(), updatedExchangeRate);
    }
    private CurrencyPair parseCurrencyPair(String pathInfo){
        if(pathInfo==null || pathInfo.length() != PATH_LENGTH){
            throw new BadRequestException("Invalid currency pair format");
        }
        String baseCode = pathInfo.substring(1, 1 + CURRENCY_CODE_LENGTH);
        String targetCode = pathInfo.substring(1 + CURRENCY_CODE_LENGTH);
        return new CurrencyPair(baseCode, targetCode);
    }
    private record CurrencyPair(String baseCode, String targetCode) {
    }
}
