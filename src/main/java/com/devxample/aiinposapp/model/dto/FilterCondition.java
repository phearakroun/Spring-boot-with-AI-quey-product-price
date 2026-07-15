package com.devxample.aiinposapp.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FilterCondition {

    /** One of: name, category, price, description, stock */
    @JsonProperty("field")
    private String field;

    /** One of: =, !=, >, >=, <, <=, contains */
    @JsonProperty("operator")
    private String operator;

    /** Value as a string; parsed to number when the field is numeric */
    @JsonProperty("value")
    private String value;
}
