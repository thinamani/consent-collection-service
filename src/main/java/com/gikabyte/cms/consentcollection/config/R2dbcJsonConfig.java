package com.gikabyte.cms.consentcollection.config;

import io.r2dbc.postgresql.codec.Json;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.springframework.data.r2dbc.dialect.PostgresDialect;

import java.util.List;

@Configuration
public class R2dbcJsonConfig {

    private final ObjectMapper objectMapper;

    public R2dbcJsonConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {

        List<Converter<?, ?>> converters = List.of(
                new JsonNodeToJsonConverter(objectMapper),
                new JsonToJsonNodeConverter(objectMapper)
        );

        // ✅ Spring Boot 4 compatible
        return R2dbcCustomConversions.of(
                org.springframework.data.r2dbc.dialect.PostgresDialect.INSTANCE,
                converters
        );
    }

    // ---------- WRITE: JsonNode -> JSONB ----------
    static class JsonNodeToJsonConverter
            implements Converter<JsonNode, Json> {

        private final ObjectMapper mapper;

        JsonNodeToJsonConverter(ObjectMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public Json convert(JsonNode source) {
            try {
                return Json.of(mapper.writeValueAsString(source));
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to convert JsonNode to JSON", e);
            }
        }
    }

    // ---------- READ: JSONB -> JsonNode ----------
    static class JsonToJsonNodeConverter
            implements Converter<Json, JsonNode> {

        private final ObjectMapper mapper;

        JsonToJsonNodeConverter(ObjectMapper mapper) {
            this.mapper = mapper;
        }

        @Override
        public JsonNode convert(Json source) {
            try {
                return mapper.readTree(source.asString());
            } catch (Exception e) {
                throw new IllegalArgumentException("Failed to convert JSON to JsonNode", e);
            }
        }
    }
}
