package com.example.apitest.tests;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.example.apitest.base.BaseApiTest;
import com.example.apitest.model.Post;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("GET /posts")
class PostsGetTest extends BaseApiTest {

    @Test
    @DisplayName("Tüm gönderiler listelenir: 200, 100 kayıt, süre sınırı altında")
    void tumGonderilerListelenir() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)                                  // 1) status code
            .contentType(ContentType.JSON)
            .body("size()", equalTo(100))                     // 2) body değeri
            .body("[0].id", equalTo(1))
            .time(lessThan(MAX_RESPONSE_TIME_MS));            // 3) cevap süresi
    }

    @Test
    @DisplayName("Tek gönderi getirilir: alanlar, JSON şeması ve POJO eşlemesi doğru")
    void tekGonderiGetirilir() {
        Post post =
            given()
                .spec(requestSpec)
                .pathParam("id", 1)
            .when()
                .get("/posts/{id}")
            .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("userId", equalTo(1))
                .body("title", startsWith("sunt aut facere"))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"))
                .time(lessThan(MAX_RESPONSE_TIME_MS))
                .extract().as(Post.class);

        assertEquals(1, post.getId());
        assertFalse(post.getTitle().isBlank());
    }

    @Test
    @DisplayName("userId ile filtrelenir: 10 kayıt döner ve hepsi o kullanıcıya aittir")
    void kullaniciyaGoreFiltrelenir() {
        given()
            .spec(requestSpec)
            .queryParam("userId", 1)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("size()", equalTo(10))
            .body("userId", everyItem(equalTo(1)))
            .body("title", everyItem(not(emptyString())))
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    @Test
    @DisplayName("Olmayan gönderi istenirse 404 ve boş gövde döner")
    void olmayanGonderiBulunamaz() {
        given()
            .spec(requestSpec)
        .when()
            .get("/posts/{id}", 9999)
        .then()
            .statusCode(404)
            .body("size()", equalTo(0))
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }
}
