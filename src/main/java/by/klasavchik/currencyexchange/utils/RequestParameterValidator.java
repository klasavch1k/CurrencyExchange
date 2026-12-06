package by.klasavchik.currencyexchange.utils;

import by.klasavchik.currencyexchange.exception.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

public final class RequestParameterValidator {
    private RequestParameterValidator(){}
    public static void validate(HttpServletRequest request, String... parameterNames){
        List<String> errorMessages = new ArrayList<>();
        for (String parameterName : parameterNames){
            String parameterValue = request.getParameter(parameterName);
            if(parameterValue == null || parameterValue.isBlank() ){
                errorMessages.add(parameterName + " is required and must not be blank");
            }
        }
        if(!errorMessages.isEmpty()){
            throw new BadRequestException(String.join("; ",errorMessages));
        }

    }
}
