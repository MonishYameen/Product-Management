package com.example.product;

import com.example.product.model.Product;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import static io.restassured.RestAssured.*;
import static org.hamcrest.CoreMatchers.*;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ProductResourceTest {

    private static int createdId;

    @Test
    @Order(1)
    public void testCreateProduct() {
        Product p = new Product(null, "Phone", "Smartphone", 499.99, 10);
        createdId = given()
                .contentType(ContentType.JSON)
                .body(p)
                .when().post("/products")
                .then()
                .statusCode(201)
                .body("name", is("Phone"))
                .extract()
                .path("id");
        Assertions.assertTrue(createdId > 0);
    }

    @Test
    @Order(2)
    public void testGetProduct() {
        given().when().get("/products/{id}", createdId)
                .then().statusCode(200).body("id", is(createdId));
    }

    @Test
    @Order(3)
    public void testListAll() {
        given().when().get("/products")
                .then().statusCode(200);
    }

    @Test
    @Order(4)
    public void testUpdateProduct() {
        Product update = new Product(null, "Phone Pro", "Smartphone Pro", 699.99, 7);
        given().contentType(ContentType.JSON).body(update)
                .when().put("/products/{id}", createdId)
                .then().statusCode(200).body("name", is("Phone Pro")).body("price", is(699.99f));
    }

    @Test
    @Order(5)
    public void testStockCheck() {
        given().when().get("/products/{id}/stock?count=5", createdId)
                .then().statusCode(200).body("available", is(true));

        given().when().get("/products/{id}/stock?count=100", createdId)
                .then().statusCode(200).body("available", is(false));
    }

    @Test
    @Order(6)
    public void testDeleteProduct() {
        given().when().delete("/products/{id}", createdId)
                .then().statusCode(204);

        given().when().get("/products/{id}", createdId)
                .then().statusCode(404);
    }
}
