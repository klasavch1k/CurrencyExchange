package by.klasavchik.currencyexchange.filter;

import by.klasavchik.currencyexchange.dto.ErrorResponseDto;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.CurrencyAlreadyExistsException;
import by.klasavchik.currencyexchange.exception.CurrencyNotFoundException;
import by.klasavchik.currencyexchange.exception.DaoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter({"/currencies", "/currency/*"})
public class ExceptionHandlingFilter implements Filter {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletResponse response =(HttpServletResponse) servletResponse;
        try{
            filterChain.doFilter(servletRequest,response);
        }catch (DaoException e){
            writeError(response, 500, e.getMessage());
        }catch (CurrencyNotFoundException e){
            writeError(response,404,e.getMessage());
        }catch (BadRequestException e){
            writeError(response,400, e.getMessage());
        }catch (CurrencyAlreadyExistsException e){
            writeError(response, 409, e.getMessage());
        }
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        objectMapper.writeValue(response.getWriter(),
                new ErrorResponseDto(message));
    }
}
