package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.service.CurrencyService;
import by.klasavchik.currencyexchange.utils.RequestParameterValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    private static final String CODE_PARAM = "code";
    private static final String NAME_PARAM = "name";
    private static final String SIGN_PARAM = "sign";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final CurrencyService CURRENCY_SERVICE = CurrencyService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Currency> currencyAll = CURRENCY_SERVICE.findAll();
        resp.setStatus(HttpServletResponse.SC_OK);
        OBJECT_MAPPER.writeValue(resp.getWriter(), currencyAll);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        RequestParameterValidator.validate(req, CODE_PARAM, NAME_PARAM, SIGN_PARAM);
        InsertCurrencyDto insertCurrencyDto = new InsertCurrencyDto(
                req.getParameter(CODE_PARAM),
                req.getParameter(NAME_PARAM),
                req.getParameter(SIGN_PARAM)
        );
        Currency insertEntity = CURRENCY_SERVICE.add(insertCurrencyDto);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        OBJECT_MAPPER.writeValue(resp.getWriter(), insertEntity);
    }
}
