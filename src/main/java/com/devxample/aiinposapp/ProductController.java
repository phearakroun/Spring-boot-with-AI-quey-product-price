package com.devxample.aiinposapp;

import com.devxample.aiinposapp.model.ProductX;
import com.devxample.aiinposapp.model.dto.FilterCondition;
import com.devxample.aiinposapp.model.dto.FilterResponse;
import com.devxample.aiinposapp.model.dto.PromptRequest;
import com.devxample.aiinposapp.service.AiFilterService;
import com.devxample.aiinposapp.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final AiFilterService aiFilterService;

    @GetMapping
    public List<ProductX> getAll() {
        return productService.getAll();
    }

    @PostMapping("/filter")
    public ResponseEntity<FilterResponse> filterByPrompt(@Valid @RequestBody PromptRequest request) {
        List<FilterCondition> conditions = aiFilterService.parsePrompt(request.getPrompt());
        List<ProductX> filtered = productService.filter(conditions);

        FilterResponse response = new FilterResponse(
//                request.getPrompt(),
//                conditions,
//                filtered.size(),
                filtered
        );
        return ResponseEntity.ok(response);
    }

}
