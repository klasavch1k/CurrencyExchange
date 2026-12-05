package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.service.CurrencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CurrencyService currencyService = CurrencyService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo();
        if(pathInfo==null || pathInfo.equals("/") || pathInfo.isBlank()){
            throw new BadRequestException("Currency code is missing");
        }
        String code = pathInfo.substring(1);
        Currency currency = currencyService.findByCode(code);
        resp.setStatus(HttpServletResponse.SC_OK);
        objectMapper.writeValue(resp.getWriter(), currency);
    }
}
