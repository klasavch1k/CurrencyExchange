package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.ExchangeDtoReq;
import by.klasavchik.currencyexchange.dto.ExchangeDtoResp;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.service.CurrencyConversionService;
import by.klasavchik.currencyexchange.utils.BigDecimalParser;
import by.klasavchik.currencyexchange.utils.CurrencyCodeValidator;
import by.klasavchik.currencyexchange.utils.CurrencyPairValidator;
import by.klasavchik.currencyexchange.utils.RequestParameterValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class CurrencyConversionServlet extends HttpServlet {private static final String CODE_PARAM = "code";
    private static final String FROM_PARAM = "from";
    private static final String TO_PARAM = "to";
    private static final String AMOUNT_PARAM = "amount";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final CurrencyConversionService CURRENCY_CONVERSION_SERVICE = CurrencyConversionService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestParameterValidator.validate(req, FROM_PARAM,TO_PARAM,AMOUNT_PARAM);
        String baseCode = req.getParameter(FROM_PARAM);
        String targetCode = req.getParameter(TO_PARAM);
        BigDecimal amount = BigDecimalParser.parse(req.getParameter(AMOUNT_PARAM));
        ExchangeDtoReq exchangeDtoReq = new ExchangeDtoReq(
                baseCode,
                targetCode,
                amount);
        ExchangeDtoResp exchangeDtoResp = CURRENCY_CONVERSION_SERVICE.calculate(exchangeDtoReq);
        resp.setStatus(HttpServletResponse.SC_OK);
        OBJECT_MAPPER.writeValue(resp.getWriter(), exchangeDtoResp);
    }
}
