package com.example.apitest.base;

import com.example.apitest.config.ApiConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

/**
 * Tüm API testlerinin ortak ayarları. Her test sınıfı bunu extend eder;
 * böylece base URL, header ve loglama tek yerden yönetilir.
 */
public abstract class BaseApiTest {

    protected static final long MAX_RESPONSE_TIME_MS = ApiConfig.maxResponseTimeMs();

    protected static RequestSpecification requestSpec;

    @BeforeAll
    static void ortakAyarlar() {
        // Sadece test kırılırsa istek ve cevabı konsola yazar
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(ApiConfig.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }
}
