package ru.practicum.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.example.models.Courier;
import org.example.steps.CourierSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.is;

public class CourierCreateTests extends BaseTest {

    private Courier courier;
    private CourierSteps courierSteps = new CourierSteps();

    @Before
    public void setUp() {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
        courier = new Courier();
        courier.withLogin(RandomStringUtils.randomAlphabetic(12))
                .withPassword(RandomStringUtils.randomAlphanumeric(10))
                .withFirstName(RandomStringUtils.randomAlphabetic(10));
    }

    @Test
    @DisplayName("Тест на создание курьера")
    public void shouldCreateCourier() {
        courierSteps.createCourier(courier)
                .statusCode(SC_CREATED)
                .body("ok", is(true));

    }

    @Test
    @DisplayName("Тест на создание курьеров с одинаковыми данными")
    public void isPossibleToCreateIdenticalCouriers() {
        courierSteps.createCourier(courier);
        courierSteps.createCourier(courier)
                .statusCode(SC_CONFLICT)
                .body("message", is("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Тест на создание курьера без обязательного поля логин")
    public void isPossibleToCreateCourierWithoutLogin() {
        courier.withLogin("");
        courierSteps.createCourier(courier)
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Тест на создание курьера без обязательного поля пароль")
    public void isPossibleToCreateCourierWithoutPassword() {
        courier.withPassword("");
        courierSteps.createCourier(courier)
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Тест на создание курьера без обязательного поля пароль")
    public void isPossibleToCreateCourierWithoutPasswordAndLogin() {
        courier.withLogin("");
        courier.withPassword("");
        courierSteps.createCourier(courier)
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @After
    public void tearDown() {

        if (courier == null ||
                courier.getLogin() == null ||
                courier.getLogin().isEmpty() ||
                courier.getPassword() == null) {
            return;
        }

        try {
            Response loginResponse = courierSteps.loginCourier(courier).extract().response();
            if (loginResponse.statusCode() == 200) {
                Integer id = loginResponse.jsonPath().getInt("id");
                if (id != null) {
                    courierSteps.deleteCourier(id);
                }
            }
        } catch (Exception ignored) {
        }
    }

}

