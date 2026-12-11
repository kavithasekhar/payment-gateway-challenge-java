package com.checkout.payment.gateway;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;

import org.springframework.test.web.client.match.MockRestRequestMatchers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;


@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private RestTemplate restTemplate;

    private static final String MOCK_BANK_SERVER_BASE_URL = "http://localhost:8080";
    private MockRestServiceServer mockRestServiceServer;

    @BeforeEach
    void setUp() {
      mockRestServiceServer = MockRestServiceServer.bindTo(restTemplate)
          .build();
    }

    @Test
    void whenPaymentRequestIsSubmittedThenPaymentResponseWithIdAndStatusIsReturned()
        throws Exception {
      String cardNumber = "1234567789012211";
      int expiryMonth = YearMonth.now().getMonthValue();
      int expiryYear = YearMonth.now().plusYears(1).getYear();
      String currencyCode = "GBP";
      int amount = 1000;
      int cvv = 345;
      boolean authorized = true;

      PostPaymentRequest request = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
          currencyCode, amount, cvv);

      BankRequest bankRequest = new BankRequest(cardNumber,
          request.getExpiryDate(), currencyCode, amount, cvv);
      BankResponse bankResponse = new BankResponse(authorized, "0bb07405");

      mockRestServiceServer.expect(requestTo(MOCK_BANK_SERVER_BASE_URL + "/payments"))
          .andExpect(method(HttpMethod.POST))
          .andExpect(MockRestRequestMatchers.content().contentType(MediaType.APPLICATION_JSON))
          .andExpect(MockRestRequestMatchers.content().json(mapper.writeValueAsString(bankRequest)))
          .andRespond(withSuccess(mapper.writeValueAsString(bankResponse), MediaType.APPLICATION_JSON));

      MvcResult result = mvc.perform(post("/payments").contentType(MediaType.APPLICATION_JSON)
          .content(mapper.writeValueAsString(request)))
          .andExpect(status().isOk())
          .andReturn();

      PostPaymentResponse actualResponse = mapper.readValue(result.getResponse().getContentAsString(),
          PostPaymentResponse.class);

      assertNotNull(actualResponse.id());
      assertEquals(getStatus(authorized), actualResponse.status());
      assertEquals(request.getCardNumberLastFour(), actualResponse.cardNumberLastFour());
      assertEquals(expiryMonth, actualResponse.expiryMonth());
      assertEquals(expiryYear, actualResponse.expiryYear());
      assertEquals(currencyCode, actualResponse.currency());
      assertEquals(amount, actualResponse.amount());
      mockRestServiceServer.verify();

      MvcResult getResult = mvc.perform(get("/payment/" + actualResponse.id())
              .contentType(MediaType.APPLICATION_JSON))
          .andExpect(status().isOk())
          .andReturn();

      GetPaymentResponse getResponse = mapper.readValue(getResult.getResponse().getContentAsString(),
          GetPaymentResponse.class);

      assertNotNull(getResponse.id());
      assertEquals(getResponse.id(), actualResponse.id());
      assertEquals(getStatus(authorized), getResponse.status());
      assertEquals(request.getCardNumberLastFour(), getResponse.cardNumberLastFour());
      assertEquals(expiryMonth, getResponse.expiryMonth());
      assertEquals(expiryYear, getResponse.expiryYear());
      assertEquals(currencyCode, getResponse.currency());
      assertEquals(amount, getResponse.amount());
    }

  private PaymentStatus getStatus(boolean authorized) {
      return authorized? PaymentStatus.AUTHORIZED: PaymentStatus.DECLINED;
  }
}
