package by.klasavchik.currencyexchange.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Currency{
    private Long id;
    private String code;
    @JsonProperty("name")
    private String fullName;
    private String sign;
}
