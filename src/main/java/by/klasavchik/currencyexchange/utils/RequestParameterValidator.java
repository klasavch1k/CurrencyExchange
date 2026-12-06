package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

public final class RequestParameterValidator {
    private RequestParameterValidator(){}
    public static void validate(HttpServletRequest req, String...names){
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
