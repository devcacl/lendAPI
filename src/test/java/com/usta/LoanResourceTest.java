package com.usta;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class LoanResourceTest {

    @Test
    void testGetAllLoans() {
        given()
            .when().get("/api/loans")
            .then()
            .statusCode(200);
    }

    @Test
    void testCreateLoanNonExistentStudent() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"equipmentId\": 1, \"studentId\": 999, \"quantity\": 1}")
            .when().post("/api/loans")
            .then()
            .statusCode(404)
            .body("error", equalTo("Estudiante no encontrado"));
    }

    @Test
    void testCreateLoanNonExistentEquipment() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"equipmentId\": 999, \"studentId\": 1, \"quantity\": 1}")
            .when().post("/api/loans")
            .then()
            .statusCode(404)
            .body("error", equalTo("Equipo no encontrado"));
    }

    @Test
    void testCreateLoanIncompleteData() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"equipmentId\": 1}")
            .when().post("/api/loans")
            .then()
            .statusCode(400)
            .body("error", notNullValue());
    }
}
