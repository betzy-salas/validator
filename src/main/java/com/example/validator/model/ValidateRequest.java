package com.example.validator.model;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

public record ValidateRequest(
        @NotNull JsonNode schema,
        @NotNull JsonNode payload
) {}
