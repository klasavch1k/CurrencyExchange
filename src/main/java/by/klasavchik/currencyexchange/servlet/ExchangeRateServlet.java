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

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet{
    private static final int PATH_LENGTH = 7;
    private static final String RATE_PARAM = "rate";

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if(pathInfo==null || pathInfo.length() != PATH_LENGTH){
            throw new BadRequestException("Currency code is incorrect");
        }
        String baseCurrency = req.getPathInfo().substring(1, 4);
        String targetCurrency = req.getPathInfo().substring(4);
        ExchangeRate exchangeRate = exchangeRateService.findByCodes(baseCurrency, targetCurrency);
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), exchangeRate);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if(pathInfo==null || pathInfo.length() != PATH_LENGTH){
            throw new BadRequestException("Currency code is incorrect");
        }
        String baseCode = pathInfo.substring(1, 4);
        String targetCode = pathInfo.substring(4);
        RequestParameterValidator.validate(req,RATE_PARAM);
        String rateParam = req.getParameter(RATE_PARAM);
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateParam);
        }catch (NumberFormatException e) {
            throw new BadRequestException("Invalid amount format");
        }

        SaveExchangeRateDto exchangeRateDto = new SaveExchangeRateDto(
                baseCode,
                targetCode,
                rate);
        ExchangeRate update = exchangeRateService.update(exchangeRateDto);
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), update);
    }
}
