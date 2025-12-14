package org.example.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.example.models.Order;

import static config.RestConfig.*;
import static io.restassured.RestAssured.given;

public class OrderSteps {

    @Step("Создание заказа")
    public ValidatableResponse createOrder(Order order) {
        return given()
                .body(order)
                .when()
                .post(CREATE_ORDER)
                .then();
    }

    @Step("Удаление заказа")
    public ValidatableResponse closeOrder(Integer track) {
        return given()
                .queryParam("track", track)
                .when()
                .put(CLOSE_ORDER)
                .then();
    }

    @Step("Получения списка заказов")
    public ValidatableResponse getOrdersList() {
        return given()
                .when()
                .get(GET_LIST_ORDER)
                .then();
    }
}
