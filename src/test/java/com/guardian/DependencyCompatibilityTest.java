package com.guardian;

/**
 * Dependency Compatibility Tests
 * --------------------------------
 * Purpose : Catch breaking changes when dependency versions are bumped.
 * Standard : Each dependency gets its own nested class.
 *            Tests cover: class loading, core API usage, exceptions.
 *            If ANY test fails → build fails → RAG suggests fix.
 */

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DependencyCompatibilityTest {


    // ══════════════════════════════════════════
    // Spring Boot Web
    // ══════════════════════════════════════════
    @Nested
    @DisplayName("Spring Boot Web")
    class SpringBootWebTest {

        @Test
        @DisplayName("RestTemplate class must be loadable")
        void testRestTemplateExists() {
            assertDoesNotThrow(() ->
                Class.forName("org.springframework.web.client.RestTemplate")
            );
        }

        @Test
        @DisplayName("ResponseEntity class must be loadable")
        void testResponseEntityExists() {
            assertDoesNotThrow(() ->
                Class.forName("org.springframework.http.ResponseEntity")
            );
        }

        @Test
        @DisplayName("HttpStatus must have OK status")
        void testHttpStatusOk() {
            assertDoesNotThrow(() -> {
                Class<?> httpStatus = Class.forName("org.springframework.http.HttpStatus");
                Object ok = httpStatus.getField("OK").get(null);
                assertNotNull(ok);
            });
        }

        @Test
        @DisplayName("RequestMapping annotation must be loadable")
        void testRequestMappingExists() {
            assertDoesNotThrow(() ->
                Class.forName("org.springframework.web.bind.annotation.RequestMapping")
            );
        }

        @Test
        @DisplayName("RestController annotation must be loadable")
        void testRestControllerExists() {
            assertDoesNotThrow(() ->
                Class.forName("org.springframework.web.bind.annotation.RestController")
            );
        }
    }


    // ══════════════════════════════════════════
    // Log4j
    // ══════════════════════════════════════════
    @Nested
    @DisplayName("Log4j Core")
    class Log4jTest {

        @Test
        @DisplayName("LogManager class must be loadable")
        void testLogManagerExists() {
            assertDoesNotThrow(() ->
                Class.forName("org.apache.logging.log4j.LogManager")
            );
        }

        @Test
        @DisplayName("Logger must be obtainable")
        void testLoggerCreation() {
            assertDoesNotThrow(() -> {
                Class<?> logManager = Class.forName("org.apache.logging.log4j.LogManager");
                Object logger = logManager
                    .getMethod("getLogger", Class.class)
                    .invoke(null, DependencyCompatibilityTest.class);
                assertNotNull(logger);
            });
        }

        @Test
        @DisplayName("Logger must have info method")
        void testLoggerInfoMethod() {
            assertDoesNotThrow(() -> {
                Class<?> loggerClass = Class.forName("org.apache.logging.log4j.Logger");
                assertNotNull(loggerClass.getMethod("info", String.class));
            });
        }
    }


    // ══════════════════════════════════════════
    // Jackson
    // ══════════════════════════════════════════
    @Nested
    @DisplayName("Jackson Databind")
    class JacksonTest {

        @Test
        @DisplayName("ObjectMapper must be loadable")
        void testObjectMapperExists() {
            assertDoesNotThrow(() ->
                Class.forName("com.fasterxml.jackson.databind.ObjectMapper")
            );
        }

        @Test
        @DisplayName("ObjectMapper must serialize to JSON")
        void testSerializeToJson() throws Exception {
            Class<?> mapperClass = Class.forName(
                "com.fasterxml.jackson.databind.ObjectMapper"
            );
            Object mapper = mapperClass.getDeclaredConstructor().newInstance();

            // Simple POJO via map
            java.util.Map<String, String> data = new java.util.HashMap<>();
            data.put("key", "value");

            String json = (String) mapperClass
                .getMethod("writeValueAsString", Object.class)
                .invoke(mapper, data);

            assertNotNull(json);
            assertTrue(json.contains("key"));
            assertTrue(json.contains("value"));
        }

        @Test
        @DisplayName("ObjectMapper must deserialize from JSON")
        void testDeserializeFromJson() throws Exception {
            Class<?> mapperClass = Class.forName(
                "com.fasterxml.jackson.databind.ObjectMapper"
            );
            Object mapper = mapperClass.getDeclaredConstructor().newInstance();

            String json = "{\"name\":\"guardian\"}";

            Object result = mapperClass
                .getMethod("readValue", String.class, Class.class)
                .invoke(mapper, json, java.util.Map.class);

            assertNotNull(result);
        }

        @Test
        @DisplayName("JsonNode must be loadable")
        void testJsonNodeExists() {
            assertDoesNotThrow(() ->
                Class.forName("com.fasterxml.jackson.databind.JsonNode")
            );
        }
    }
}
