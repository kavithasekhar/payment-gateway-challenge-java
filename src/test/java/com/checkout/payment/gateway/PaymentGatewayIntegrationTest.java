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
      YearMonth nextYear = YearMonth.now().plusYears(1);
      int expiryMonth = nextYear.getMonthValue();
      int expiryYear = nextYear.getYear();
      String currencyCode = "GBP";
      int amount = 1000;
      String cvv = "345";
      boolean authorized = true;

      PostPaymentRequest postPaymentRequest = new PostPaymentRequest(cardNumber, expiryMonth, expiryYear,
          currencyCode, amount, cvv);

      BankRequest bankRequest = new BankRequest(cardNumber,
          postPaymentRequest.getExpiryDate(), currencyCode, amount, cvv);
      BankResponse bankResponse = new BankResponse(authorized, "0bb07405");

      mockRestServiceServer.expect(requestTo(MOCK_BANK_SERVER_BASE_URL + "/payments"))
          .andExpect(method(HttpMethod.POST))
          .andExpect(MockRestRequestMatchers.content().contentType(MediaType.APPLICATION_JSON))
          .andExpect(MockRestRequestMatchers.content().json(mapper.writeValueAsString(bankRequest)))
          .andRespond(withSuccess(mapper.writeValueAsString(bankResponse), MediaType.APPLICATION_JSON));

      MvcResult result = mvc.perform(post("/payments").contentType(MediaType.APPLICATION_JSON)
          .content(mapper.writeValueAsString(postPaymentRequest)))
          .andExpect(status().isOk())
          .andReturn();

      PostPaymentResponse actualPostResponse = mapper.readValue(result.getResponse().getContentAsString(),
          PostPaymentResponse.class);

      assertNotNull(actualPostResponse.id());
      assertEquals(getStatus(authorized), actualPostResponse.status());
      assertEquals(postPaymentRequest.getCardNumberLastFour(), actualPostResponse.cardNumberLastFour());
      assertEquals(expiryMonth, actualPostResponse.expiryMonth());
      assertEquals(expiryYear, actualPostResponse.expiryYear());
      assertEquals(currencyCode, actualPostResponse.currency());
      assertEquals(amount, actualPostResponse.amount());
      mockRestServiceServer.verify();

      MvcResult getResult = mvc.perform(get("/payment/" + actualPostResponse.id())
              .contentType(MediaType.APPLICATION_JSON))
          .andExpect(status().isOk())
          .andReturn();

      GetPaymentResponse actualGetResponse = mapper.readValue(getResult.getResponse().getContentAsString(),
          GetPaymentResponse.class);

      assertNotNull(actualGetResponse.id());
      assertEquals(actualGetResponse.id(), actualPostResponse.id());
      assertEquals(getStatus(authorized), actualGetResponse.status());
      assertEquals(postPaymentRequest.getCardNumberLastFour(), actualGetResponse.cardNumberLastFour());
      assertEquals(expiryMonth, actualGetResponse.expiryMonth());
      assertEquals(expiryYear, actualGetResponse.expiryYear());
      assertEquals(currencyCode, actualGetResponse.currency());
      assertEquals(amount, actualGetResponse.amount());
    }

  private PaymentStatus getStatus(boolean authorized) {
      return authorized? PaymentStatus.AUTHORIZED: PaymentStatus.DECLINED;
  }
}
