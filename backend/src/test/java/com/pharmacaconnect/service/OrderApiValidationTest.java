package com.pharmacaconnect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.pharmacaconnect.controller.OrderController;
import com.pharmacaconnect.dto.CreateOrderRequest;
import com.pharmacaconnect.dto.OrderResponse;
import com.pharmacaconnect.entity.OrderStatus;
import com.pharmacaconnect.exception.ApiExceptionHandler;
import com.pharmacaconnect.exception.ForbiddenException;
import com.pharmacaconnect.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import java.util.List;

class OrderApiValidationTest {
    private StubOrderService orders;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        orders = new StubOrderService();
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mvc = MockMvcBuilders.standaloneSetup(new OrderController(orders))
            .setControllerAdvice(new ApiExceptionHandler())
            .setValidator(validator)
            .build();
    }

    @Test
    void invalidOrderRequestReturnsStructuredValidationErrors() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"listingId\":1,\"quantity\":0}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.errors").isArray());

        assertEquals(0, orders.placeCalls);
    }

    @Test
    void malformedJsonReturnsSafeBadRequestResponse() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"listingId\":"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("Request body contains invalid or malformed JSON"));
    }

    @Test
    void unauthenticatedOrderRequestReturns401WithoutCallingService() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"listingId\":1,\"quantity\":2}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success").value(false));

        assertEquals(0, orders.placeCalls);
    }

    @Test
    void invalidOrderStatusEnumReturns400BeforeServiceCall() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USER_ID", 8L);
        mvc.perform(patch("/api/v1/orders/4/status")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DELIVERED\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Request body contains invalid or malformed JSON"));

        assertEquals(0, orders.decideCalls);
    }

    @Test
    void missingOrderResourceReturnsSafe404Json() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USER_ID", 9L);
        orders.mineFailure = new NotFoundException("User not found");

        mvc.perform(get("/api/v1/orders/mine").session(session))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void forbiddenOrderAccessReturns403Json() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USER_ID", 9L);
        orders.mineFailure = new ForbiddenException("Account is not active");

        mvc.perform(get("/api/v1/orders/mine").session(session))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("Account is not active"));
    }

    @Test
    void invalidOrderStateTransitionReturns409Json() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("USER_ID", 9L);
        orders.mineFailure = new IllegalStateException("Only pending orders can be changed");

        mvc.perform(get("/api/v1/orders/mine").session(session))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("Only pending orders can be changed"));
    }

    private static class StubOrderService extends OrderService {
        private int placeCalls;
        private int decideCalls;
        private RuntimeException mineFailure;

        StubOrderService() {
            super(null, null, null, null, null);
        }

        @Override
        public com.pharmacaconnect.dto.OrderResponse place(Long userId, CreateOrderRequest request) {
            placeCalls++;
            return null;
        }

        @Override
        public List<OrderResponse> mine(Long userId) {
            if (mineFailure != null) throw mineFailure;
            return List.of();
        }

        @Override
        public OrderResponse decide(Long userId, Long orderId, OrderStatus status) {
            decideCalls++;
            return null;
        }
    }
}
