package com.devxample.aiinposapp.model.dto;

import com.devxample.aiinposapp.model.ProductX;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class FilterResponse {
//    private String prompt;
//    private List<FilterCondition> parsedConditions;
//    private int resultCount;
    private List<ProductX> products;
}
