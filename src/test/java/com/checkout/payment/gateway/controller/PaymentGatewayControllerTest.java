package com.checkout.payment.gateway.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.service.PaymentGatewayService;
import java.time.YearMonth;
import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(PaymentGatewayController.class)
class PaymentGatewayControllerTest {

  @Autowired
  private MockMvc mvc;

  @MockBean
  private PaymentGatewayService paymentGatewayService;

  @Autowired
  private ObjectMapper mapper;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    UUID id = UUID.randomUUID();
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String currencyCode = "GBP";
    int amount = 1000;

    GetPaymentResponse expectedResponse = new GetPaymentResponse(id, status, cardNumberLastFour,
        expiryMonth, expiryYear, currencyCode, amount);

    when(paymentGatewayService.getPaymentById(id)).thenReturn(expectedResponse);

    MvcResult result = mvc.perform(get("/payment/" + id))
        .andExpect(status().isOk())
        .andReturn();

    GetPaymentResponse actualResponse = mapper.readValue(result.getResponse().getContentAsString(),
        GetPaymentResponse.class);

    assertEquals(expectedResponse, actualResponse);
  }

  @Test
  void whenPaymentWithIdDoesNotExistThen404IsReturned() throws Exception {
    UUID id = UUID.randomUUID();

    when(paymentGatewayService.getPaymentById(id)).thenThrow(new EventProcessingException("Invalid ID"));

    mvc.perform(get("/payment/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Page not found: Invalid ID"));
  }

  @Test
  void whenNewPaymentIsSubmittedThenPaymentWithIDAndStatusIsReturned() throws Exception {
    String cardNumber = "1234567789012211";
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";
    PaymentStatus status = PaymentStatus.AUTHORIZED;

    PostPaymentRequest request = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
        currencyCode, amount, cvv);
    PostPaymentResponse expectedResponse = new PostPaymentResponse(UUID.randomUUID(), status,
        request.getCardNumberLastFour(), expiryMonth, expiryYear, currencyCode, amount);

    when(paymentGatewayService.processPayment(request)).thenReturn(expectedResponse);

    MvcResult result = mvc.perform(post("/payments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andReturn();

    PostPaymentResponse actualResponse = mapper.readValue(result.getResponse().getContentAsString(),
        PostPaymentResponse.class);

    assertEquals(expectedResponse, actualResponse);
  }

}
