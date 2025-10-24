package com.example.validator.controller;

import com.example.validator.model.ValidateRequest;
import com.example.validator.services.ValidationJsonsKema;
import com.example.validator.services.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/validate")
public class ValidationController {

    private final ValidationService service;
    private final ValidationJsonsKema validationJsonsKema;


    @PostMapping
    public ResponseEntity<?> validate(@RequestBody ValidateRequest request) {
        var result = service.validate(request.schema(), request.payload());
        if (result.valid()) return ResponseEntity.ok(result);
        return ResponseEntity.badRequest().body(result);
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateKema(@RequestBody ValidateRequest request) {
        var result = validationJsonsKema.validate(request.schema(), request.payload());
        if (result.valid()) return ResponseEntity.ok(result);
        return ResponseEntity.badRequest().body(result);
    }
}

