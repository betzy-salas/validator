package com.example.validator.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ValidationService {

    private static final JsonSchemaFactory FACTORY =
            JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);

    public ValidateResult validate(JsonNode schemaNode, JsonNode payload) {
        try {
            JsonSchema schema = FACTORY.getSchema(schemaNode);

            Set<ValidationMessage> violations = schema.validate(payload);

            if (violations.isEmpty()) {
                return new ValidateResult(true, List.of());
            } else {
                var errors = violations.stream()
                        .map(vm -> new Error(pathOf(vm), vm.getCode(), vm.getMessage()))
                        .toList();
                return new ValidateResult(false, errors);
            }
        } catch (Exception e) {
            return new ValidateResult(false,
                    List.of(new Error("$", "schema.error", "InValid schema: " + e.getMessage())));
        }
    }

    public record ValidateResult(boolean valid, List<Error> errors) { }
    public record Error(String path, String code, String message) { }


    private static String pathOf(ValidationMessage vm) {
        return vm.getInstanceLocation() != null ? vm.getInstanceLocation().toString() : "$";
    }

}

