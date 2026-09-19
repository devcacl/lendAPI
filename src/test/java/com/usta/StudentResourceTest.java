package com.usta;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;

@QuarkusTest
class StudentResourceTest {

    @Test
    void testGetAllStudents() {
        given()
            .when().get("/api/students")
            .then()
            .statusCode(200);
    }

    @Test
    void testGetStudentByIdNotFound() {
        given()
            .when().get("/api/students/999")
            .then()
            .statusCode(404)
            .body("error", equalTo("Estudiante no encontrado"));
    }

    @Test
    void testCreateStudentInvalidEmail() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\": \"Carlos Mendoza\", \"email\": \"correo-invalido\", \"program\": \"Ingeniería\"}")
            .when().post("/api/students")
            .then()
            .statusCode(400)
            .body("error", notNullValue());
    }
}
