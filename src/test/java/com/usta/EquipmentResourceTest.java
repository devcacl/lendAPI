package com.usta;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class EquipmentResourceTest {

    @Test
    void testGetAllEquipments() {
        given()
            .when().get("/api/equipments")
            .then()
            .statusCode(200);
    }

    @Test
    void testGetEquipmentByIdNotFound() {
        given()
            .when().get("/api/equipments/999")
            .then()
            .statusCode(404)
            .body("error", equalTo("Equipo no encontrado"));
    }

    @Test
    void testCreateEquipmentIncompleteData() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Proyector Epson\"}")
            .when().post("/api/equipments")
            .then()
            .statusCode(400)
            .body("error", notNullValue());
    }
}
