package ru.practicum.tests;

import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;

import net.datafaker.Faker;
import org.example.models.Order;
import org.example.steps.OrderSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.core.IsNull.notNullValue;

public class OrderListTests extends BaseTest {

    private Order order;
    private OrderSteps orderSteps = new OrderSteps();
    private Integer track;

    @Before
    public void setUp() {
        RestAssured.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
        Random random = new Random();
        Faker faker = new Faker();

        String prefix = random.nextBoolean() ? "+7" : "8";

        String phone = prefix + " " +
                (100 + random.nextInt(900)) + " " +
                (100 + random.nextInt(900)) + " " +
                (10 + random.nextInt(90)) + " " +
                (10 + random.nextInt(90));

        String deliveryDate = LocalDate.now().plusDays(1 + random.nextInt(10))
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        order = new Order();
        order.withFirstName(faker.name().firstName())
                .withLastName(faker.name().lastName())
                .withAddress(faker.address().streetAddress())
                .withMetroStation(1 + random.nextInt(22))
                .withPhone(phone)
                .withRentTime(1 + random.nextInt(10))
                .withDeliveryDate(deliveryDate)
                .withComment(faker.lorem().sentence(20));
    }

    @Test
    @DisplayName("Проверка получения списка заказов")
    public void shouldGetOrdersList() {
        this.track = orderSteps.createOrder(order)
                .extract().path("track");;
        orderSteps.getOrdersList()
                .statusCode(SC_OK)
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0));
    }

    @After
    public void tearDown() {
        if (track == null) {
            return;
        }
        try {
            orderSteps.closeOrder(track);
        } catch (Exception e) {
        }
    }
}
