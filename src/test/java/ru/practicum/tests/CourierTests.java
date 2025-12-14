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

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

public class CourierTests extends BaseTest {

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
                .statusCode(201)
                .body("ok", is(true));

    }

    @Test
    @DisplayName("Тест на логин курьера")
    public void shouldLoginCourierTest() {
        courierSteps.createCourier(courier);
        courierSteps.loginCourier(courier)
                .statusCode(200)
                .body("id", notNullValue());

    }

    @Test
    @DisplayName("Тест на создание курьеров с одинаковыми данными")
    public void isPossibleToCreateIdenticalCouriers() {
        courierSteps.createCourier(courier);
        courierSteps.createCourier(courier)
                .statusCode(409)
                .body("message", is("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Тест на создание курьера без обязательного поля логин")
    public void isPossibleToCreateCourierWithoutLogin() {
        courier.withLogin("");
        courierSteps.createCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Тест на создание курьера без обязательного поля пароль")
    public void isPossibleToCreateCourierWithoutPassword() {
        courier.withPassword("");
        courierSteps.createCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера без обязательного поля логин")
    public void isPossibleToLogInWithoutLogin() {
        courierSteps.createCourier(courier);
        courier.withLogin("");
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера без обязательного поля пароль")
    public void isPossibleToLogInWithoutPassword() {
        courierSteps.createCourier(courier);
        courier.withPassword("");
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера без обязательных полей логина и пароля")
    public void isPossibleToLogInWithoutPasswordAndLogin() {
        courierSteps.createCourier(courier);
        courier.withLogin("");
        courier.withPassword("");
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера с неверным логином")
    public void isPossibleLogInWithIncorrectLogin() {
        courierSteps.createCourier(courier);
        courier.withLogin("wrongLogin");
        courierSteps.loginCourier(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера с неверным паролем")
    public void isPossibleLogInWithIncorrectPassword() {
        courierSteps.createCourier(courier);
        courier.withPassword("wrongPassword");
        courierSteps.loginCourier(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Тест на авторизацию курьера с неверными логином и паролем")
    public void isPossibleLogInWithIncorrectPasswordAndLogin() {
        courierSteps.createCourier(courier);
        courier.withLogin("wrongLogin");
        courier.withPassword("wrongPassword");
        courierSteps.loginCourier(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Тест на возвращение ошибки, при попытке авторизации с отсутствующим полем логин")
    public void isPossibleLogInWithLoginNull() {
        courierSteps.createCourier(courier);
        courier.withLogin(null);
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    //Сомнительный код, падает 504
    @Test
    @DisplayName("Тест на возвращение ошибки, при попытке авторизации с отсутствующим полем пароль")
    public void isPossibleLogInWithPasswordNull() {
        courierSteps.createCourier(courier);
        courier.withPassword(null);
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    //Сомнительный код, падает 504
    @Test
    @DisplayName("Тест на возвращение ошибки, при попытке авторизации с отсутствующими полями логин и пароль")
    public void isPossibleLogInWithPasswordAndLoginNull() {
        courierSteps.createCourier(courier);
        courier.withLogin(null);
        courier.withPassword(null);
        courierSteps.loginCourier(courier)
                .statusCode(400)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Тест для авторизации с несуществующим логином")
    public void isPossibleLogInWithNonExistentLogin () {
        courier.withLogin("NonExistentLogin");
        courierSteps.loginCourier(courier)
                .statusCode(404)
                .body("message", is("Учетная запись не найдена"));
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

