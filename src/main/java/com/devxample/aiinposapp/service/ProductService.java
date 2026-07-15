package com.devxample.aiinposapp.service;

import com.devxample.aiinposapp.ProductRepo;
import com.devxample.aiinposapp.model.ProductX;
import com.devxample.aiinposapp.model.dto.FilterCondition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo repo;

    public List<ProductX> getAll() {
        return repo.findAll();
    }

    public List<ProductX> filter(List<FilterCondition> conditions) {
        List<ProductX> products = repo.findAll();
        if (conditions == null || conditions.isEmpty()) {
            return products;
        }

        List<ProductX> result = new ArrayList<>();
        for (ProductX p : products) {
            boolean matchesAll = true;
            for (FilterCondition c : conditions) {
                if (!matches(p, c)) {
                    matchesAll = false;
                    break;
                }
            }
            if (matchesAll) {
                result.add(p);
            }
        }
        return result;
    }

    private boolean matches(ProductX p, FilterCondition c) {
        String field = c.getField() == null ? "" : c.getField().toLowerCase();
        String operator = c.getOperator() == null ? "=" : c.getOperator();
        String value = c.getValue();

        return switch (field) {
            case "price" -> compareNumeric(p.getPrice(), operator, value);
            case "stock" -> compareNumeric(p.getStock(), operator, value);
            case "name" -> compareText(p.getName(), operator, value);
            case "category" -> compareText(p.getCategory(), operator, value);
            case "description" -> compareText(p.getDescription(), operator, value);
            default -> true;
        };
    }

    private boolean compareNumeric(double actual, String operator, String rawValue) {
        double value;
        try {
            value = Double.parseDouble(rawValue.replaceAll("[^0-9.\\-]", ""));
        } catch (NumberFormatException e) {
            return false;
        }

        return switch (operator) {
            case ">" -> actual > value;
            case ">=" -> actual >= value;
            case "<" -> actual < value;
            case "<=" -> actual <= value;
            case "!=" -> actual != value;
            case "=" -> actual == value;
            default -> false;
        };
    }

    private boolean compareText(String actual, String operator, String value) {
        if (actual == null || value == null) return false;
        String a = actual.toLowerCase();
        String v = value.toLowerCase();

        return switch (operator) {
            case "contains" -> a.contains(v);
            case "=" -> a.equals(v);
            case "!=" -> !a.equals(v);
            default -> a.contains(v);
        };
    }
}
