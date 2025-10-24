package com.example.validator.services;

import com.example.validator.model.ErrorResult;
import com.example.validator.model.ValidateResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.erosb.jsonsKema.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ValidationJsonsKema {

    private static final ValidatorConfig CONFIG =
            new ValidatorConfig(FormatValidationPolicy.ALWAYS);

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public ValidateResult validate(JsonNode schemaNode, JsonNode payload) {
        try {
            Schema schema = new SchemaLoader(new JsonParser(schemaNode.toString()).parse()).load();
            Validator validator = Validator.create(schema, CONFIG);

            ValidationFailure failure =
                    validator.validate(new JsonParser(payload.toString()).parse());
            if (failure == null) {
                return new ValidateResult(true, List.of());
            }

            List<ErrorResult> errors = flattenFailures(failure.toJSON().toString());
            return new ValidateResult(false, errors);

        } catch (Exception e) {
            return new ValidateResult(false,
                    List.of(new ErrorResult("$", "schema.error", "Invalid schema: " + e.getMessage())));
        }
    }


    private static List<ErrorResult> flattenFailures(String failureJson) {
        try {
            var root = MAPPER.readTree(failureJson);
            var out  = new ArrayList<ErrorResult>();
            walk(root, out);
            if (out.isEmpty()) {
                out.add(new ErrorResult("$",
                        root.path("keyword").asText("validation.error"),
                        root.path("message").asText("invalid")));
            }
            return out;
        } catch (Exception ex) {
            return List.of(new ErrorResult("$", "validation.error", "Unable to read failures"));
        }
    }

    private static void walk(JsonNode node, List<ErrorResult> out) {
        for (String k : List.of("details", "causes", "errors", "subErrors")) {
            if (node.has(k) && node.get(k).isArray()) {
                for (JsonNode child : node.get(k)) walk(child, out);
            }
        }

        String keyword = node.path("keyword").asText(null);
        String message = node.path("message").asText(null);
        boolean hasChildren = hasChildren(node);
        if (hasChildren && isContainer(keyword)) return;

        if (keyword != null || message != null) {
            String path = node.path("instanceRef").isTextual()
                    ? node.get("instanceRef").asText()
                    : "$";
            out.add(new ErrorResult(path, keyword != null ? keyword : "validation.error",
                    message != null ? message : "invalid"));
        }
    }

    private static boolean hasChildren(JsonNode n) {
        for (String k : List.of("details", "causes", "errors", "subErrors")) {
            if (n.has(k) && n.get(k).isArray() && n.get(k).size() > 0) return true;
        }
        return false;
    }

    private static boolean isContainer(String kw) {
        return "allOf".equals(kw) || "anyOf".equals(kw) || "oneOf".equals(kw)
                || "if".equals(kw) || "then".equals(kw) || "else".equals(kw);
    }
}