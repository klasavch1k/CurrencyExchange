package by.klasavchik.currencyexchange.filter;

import by.klasavchik.currencyexchange.dto.ErrorResponseDto;
import by.klasavchik.currencyexchange.exception.BadRequestException;
import by.klasavchik.currencyexchange.exception.ResourceAlreadyExistsException;
import by.klasavchik.currencyexchange.exception.ResourceNotFoundException;
import by.klasavchik.currencyexchange.exception.DaoException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static jakarta.servlet.http.HttpServletResponse.*;

@WebFilter(urlPatterns = {
        "/currencies",
        "/currency/*",
        "/exchangeRates",
        "/exchangeRate/*",
        "/exchange"
})
public class ExceptionHandlingFilter implements Filter {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletResponse response =(HttpServletResponse) servletResponse;
        try{
            filterChain.doFilter(servletRequest,response);
        }catch (ResourceNotFoundException e){
            writeError(response,SC_NOT_FOUND,e.getMessage());
        }catch (BadRequestException e){
            writeError(response,SC_BAD_REQUEST, e.getMessage());
        }catch (ResourceAlreadyExistsException e){
            writeError(response, SC_CONFLICT, e.getMessage());
        }catch (DaoException e){
            writeError(response, SC_INTERNAL_SERVER_ERROR, "Server error");
        }catch (Exception e){
            writeError(response, SC_INTERNAL_SERVER_ERROR, "Unexpected server error");
        }
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.resetBuffer();
        OBJECT_MAPPER.writeValue(response.getWriter(),
                new ErrorResponseDto(message));
    }
}
