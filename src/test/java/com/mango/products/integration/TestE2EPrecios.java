package com.mango.products.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("Pruebas End-to-End (E2E) con RestAssured")
class TestE2EPrecios {

    @LocalServerPort
    private int port;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("productsdb")
            .withUsername("products_user")
            .withPassword("products_pass");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
    }

    @Test
    @DisplayName("E2E: Crear producto, agregar precios validando solapamiento, y consultar historial")
    void workflowCompleto() {
        // 1. Crear producto
        String nombreProducto = "Zapatillas E2E";
        int productoId = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "name": "%s",
                    "description": "Edición de prueba"
                }
            """.formatted(nombreProducto))
        .when()
            .post("/products")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo(nombreProducto))
            .extract().path("id");

        // 2. Agregar precio vigente (enero a junio)
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "value": 99.99,
                    "initDate": "2024-01-01",
                    "endDate": "2024-06-30"
                }
            """)
        .when()
            .post("/products/{id}/prices", productoId)
        .then()
            .statusCode(201)
            .body("value", equalTo(99.99f));

        // 3. Intentar agregar precio solapado (marzo)
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "value": 150.00,
                    "initDate": "2024-03-01",
                    "endDate": "2024-03-31"
                }
            """)
        .when()
            .post("/products/{id}/prices", productoId)
        .then()
            .statusCode(409); // Conflict - Solapamiento

        // 4. Agregar precio sin endDate (vigente permanentemente a partir de julio)
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                    "value": 120.00,
                    "initDate": "2024-07-01"
                }
            """)
        .when()
            .post("/products/{id}/prices", productoId)
        .then()
            .statusCode(201);

        // 5. Consultar precio vigente en abril (debería ser 99.99)
        given()
        .when()
            .get("/products/{id}/prices?date=2024-04-15", productoId)
        .then()
            .statusCode(200)
            .body("value", equalTo(99.99f));

        // 6. Consultar precio vigente en diciembre (debería ser 120.00)
        given()
        .when()
            .get("/products/{id}/prices?date=2024-12-01", productoId)
        .then()
            .statusCode(200)
            .body("value", equalTo(120.0f));

        // 7. Consultar historial completo
        given()
        .when()
            .get("/products/{id}/prices", productoId)
        .then()
            .statusCode(200)
            .body("name", equalTo(nombreProducto))
            .body("prices", hasSize(2))
            .body("prices[0].value", equalTo(99.99f))
            .body("prices[1].value", equalTo(120.0f));
    }
}
