package com.example.apitest.tests;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.example.apitest.base.BaseApiTest;
import com.example.apitest.model.Post;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("POST /posts")
class PostsPostTest extends BaseApiTest {

    @Test
    @DisplayName("POJO ile gönderi oluşturulur: 201, gönderilen değerler cevapta döner")
    void pojoIleGonderiOlusturulur() {
        Post istek = new Post(1, "Regresyon testi", "Rest Assured ile yazıldı");

        Post olusan =
            given()
                .spec(requestSpec)
                .body(istek)                                  // request body (POJO -> JSON)
            .when()
                .post("/posts")
            .then()
                .statusCode(201)                              // 1) status code
                .body("title", equalTo("Regresyon testi"))    // 2) body değerleri
                .body("body", equalTo("Rest Assured ile yazıldı"))
                .body("userId", equalTo(1))
                .body("id", notNullValue())
                .time(lessThan(MAX_RESPONSE_TIME_MS))         // 3) cevap süresi
                .extract().as(Post.class);

        assertNotNull(olusan.getId());
        assertEquals(istek.getTitle(), olusan.getTitle());
    }

    @Test
    @DisplayName("Ham JSON metniyle gönderi oluşturulur: 201 ve beklenen alanlar")
    void jsonMetniyleGonderiOlusturulur() {
        String json = """
                {
                  "title": "foo",
                  "body": "bar",
                  "userId": 7
                }
                """;

        given()
            .spec(requestSpec)
            .body(json)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("title", equalTo("foo"))
            .body("body", equalTo("bar"))
            .body("userId", equalTo(7))
            .body("id", equalTo(101))      // JSONPlaceholder yeni kayda hep 101 numarasını verir
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }
}
