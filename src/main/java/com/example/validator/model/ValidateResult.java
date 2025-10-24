package com.example.validator.model;

import java.util.List;

public record ValidateResult(boolean valid, List<ErrorResult> errors) { }
