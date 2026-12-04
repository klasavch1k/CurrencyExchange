package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dao.CurrencyDao;
import by.klasavchik.currencyexchange.dto.InsertCurrencyDto;
import by.klasavchik.currencyexchange.entity.Currency;
import by.klasavchik.currencyexchange.service.CurrencyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final CurrencyService currencyService = CurrencyService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        //TODO: сделать отдельный фильтр
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        String json = objectMapper.writeValueAsString(CurrencyDao.getInstance().findAll());
        resp.getWriter().write(json);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        InsertCurrencyDto insertCurrencyDto = new InsertCurrencyDto(
                req.getParameter("code"),
                req.getParameter("name"),
                req.getParameter("sign")
        );
        Currency insertEntity = currencyService.add(insertCurrencyDto);
        String json = objectMapper.writeValueAsString(insertEntity);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.getWriter().write(json);

    }
}
