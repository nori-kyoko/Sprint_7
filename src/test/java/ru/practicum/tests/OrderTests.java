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
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import static org.apache.http.HttpStatus.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Random;

import static org.hamcrest.core.IsNull.notNullValue;

@RunWith(Parameterized.class)
public class OrderTests extends BaseTest {

    private Order order;
    private String[] colorOption;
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
                .withComment(faker.lorem().sentence(20))
                .withColor(colorOption);
    }

    public OrderTests(String[] colorOption, String displayName) {
        this.colorOption = colorOption;
    }

    @Parameterized.Parameters(name = "Цвет: {1}")
    public static Collection<Object[]> getColorOptions() {
        return Arrays.asList(new Object[][] {
                { new String[]{"BLACK"}, "Черный" },
                { new String[]{"GREY"}, "Серый" },
                { new String[]{"BLACK", "GREY"}, "Черный и серый" },
                { null, "Без цвета" }
        });
    }

    @Test
    @DisplayName("Проверка создания заказа с разными вариантами цвета")
    public void shouldCreateOrderWithDifferentColorOptions() {
        this.track = orderSteps.createOrder(order)
                .statusCode(SC_CREATED)
                .body("track", notNullValue())
                .extract().path("track");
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