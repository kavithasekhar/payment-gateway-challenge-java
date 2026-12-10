package com.checkout.payment.gateway.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.service.PaymentGatewayService;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@WebMvcTest(PaymentGatewayController.class)
class PaymentGatewayControllerTest {

  @Autowired
  private MockMvc mvc;

  @MockBean
  PaymentGatewayService paymentGatewayService;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    UUID id = UUID.randomUUID();
    PaymentStatus status = PaymentStatus.AUTHORIZED;
    int cardNumberLastFour = 1234;
    int expiryMonth = YearMonth.now().getMonthValue();
    int expiryYear = YearMonth.now().plusYears(1).getYear();
    String currencyCode = "GBP";
    int amount = 1000;

    GetPaymentResponse getPaymentResponse = new GetPaymentResponse(id, status, cardNumberLastFour,
        expiryMonth, expiryYear, currencyCode, amount);

    when(paymentGatewayService.getPaymentById(id)).thenReturn(getPaymentResponse);

    mvc.perform(MockMvcRequestBuilders.get("/payment/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(status.getName()))
        .andExpect(jsonPath("$.cardNumberLastFour").value(cardNumberLastFour))
        .andExpect(jsonPath("$.expiryMonth").value(expiryMonth))
        .andExpect(jsonPath("$.expiryYear").value(expiryYear))
        .andExpect(jsonPath("$.currency").value(currencyCode))
        .andExpect(jsonPath("$.amount").value(amount));
  }

  @Test
  void whenPaymentWithIdDoesNotExistThen404IsReturned() throws Exception {
    UUID id = UUID.randomUUID();

    when(paymentGatewayService.getPaymentById(id)).thenThrow(new EventProcessingException("ID not found"));

    mvc.perform(MockMvcRequestBuilders.get("/payment/" + id))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Page not found"));
  }
}
