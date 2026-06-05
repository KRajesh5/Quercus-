package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectMock;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StoreTransactionIntegrationTest {

    @InjectMock
    LegacyStoreManagerGateway legacyGateway;

    @Test
    void testLegacySystemNotNotifiedOnDuplicateStoreName() {

        String storeName = "Store_" + System.nanoTime();

        given()
                .contentType("application/json")
                .body("""
                    {
                      "name":"%s",
                      "quantityProductsInStock":5
                    }
                    """.formatted(storeName))
                .when()
                .post("/store")
                .then()
                .statusCode(201);

        verify(legacyGateway, timeout(2000).times(1))
                .createStoreOnLegacySystem(any(Store.class));

        clearInvocations(legacyGateway);

        given()
                .contentType("application/json")
                .body("""
                    {
                      "name":"%s",
                      "quantityProductsInStock":10
                    }
                    """.formatted(storeName))
                .when()
                .post("/store")
                .then()
                .statusCode(409);

        verify(legacyGateway, after(1000).never())
                .createStoreOnLegacySystem(any(Store.class));
    }
}