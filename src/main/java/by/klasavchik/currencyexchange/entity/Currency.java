package by.klasavchik.currencyexchange.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Currency{
    private long id;
    private String code;
    private String fullName;
    private String sign;
}
