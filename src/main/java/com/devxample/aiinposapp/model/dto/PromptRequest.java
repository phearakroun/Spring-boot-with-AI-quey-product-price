package com.devxample.aiinposapp.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PromptRequest {

    @NotBlank(message = "prompt must not be blank")
    private String prompt;
}
