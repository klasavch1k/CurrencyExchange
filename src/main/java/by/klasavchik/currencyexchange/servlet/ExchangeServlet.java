package by.klasavchik.currencyexchange.servlet;

import by.klasavchik.currencyexchange.dto.ExchangeDtoReq;
import by.klasavchik.currencyexchange.dto.ExchangeDtoResp;
import by.klasavchik.currencyexchange.service.ExchangeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final by.klasavchik.currencyexchange.service.ExchangeService exchangeService = ExchangeService.getInstance();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ExchangeDtoReq exchangeDtoReq = new ExchangeDtoReq(
        req.getParameter("from"),
        req.getParameter("to"),
        new BigDecimal(req.getParameter("amount")));
        ExchangeDtoResp exchangeDtoResp = exchangeService.calculate(exchangeDtoReq);
        String json = objectMapper.writeValueAsString(exchangeDtoResp);
        resp.getWriter().write(json);

    }
}
