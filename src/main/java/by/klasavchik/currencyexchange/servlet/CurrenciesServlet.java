package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.DaoException;
import by.klasavchik.currencyexchange.service.CurrencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    private static final String CODE_PARAM = "code";
    private static final String NAME_PARAM = "name";
    private static final String SIGN_PARAM = "sign";

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CurrencyService currencyService = CurrencyService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setStatus(HttpServletResponse.SC_OK);
        List<Currency> currencyAll = currencyService.findAll();
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), currencyAll);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        validateRequiredParameters(req, CODE_PARAM, NAME_PARAM, SIGN_PARAM);
        InsertCurrencyDto insertCurrencyDto = new InsertCurrencyDto(
                req.getParameter(CODE_PARAM),
                req.getParameter(NAME_PARAM),
                req.getParameter(SIGN_PARAM)
        );
        Currency insertEntity = currencyService.add(insertCurrencyDto);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        objectMapper.writeValue(resp.getWriter(), insertEntity);
    }
    private void validateRequiredParameters(HttpServletRequest req, String...names){
        List<String> errorMessages = new ArrayList<>();
        for (String par : names){
            String parameter = req.getParameter(par);
            if(parameter == null || parameter.isBlank() ){
                errorMessages.add(par + " is empty");
            }
        }
        if(!errorMessages.isEmpty()){
            throw new BadRequestException(String.join("; ",errorMessages));
        }

    }
}
