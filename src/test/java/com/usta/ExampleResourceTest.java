package com.usta;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class ExampleResourceTest {
    @Test
    void testApiHealth() {
        given()
                .when().get("/api/equipments")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1));
    }
}