package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.exception.AcquiringBankException;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class DefaultAcquiringBankClientTest {

  private static final String MOCK_BANK_SERVER_BASE_URL = "http://localhost:8080";
  private final RestTemplate restTemplate = new RestTemplate();
  private final AcquiringBankClient defaultAcquiringBankClient =
      new DefaultAcquiringBankClient(restTemplate, MOCK_BANK_SERVER_BASE_URL);

  private final MockRestServiceServer mockBankServer = MockRestServiceServer.bindTo(restTemplate)
      .build();
  private final ObjectMapper mapper = new ObjectMapper();

  @ParameterizedTest
  @CsvSource({"1234567890123451, true", "1234567890123452, false"})
  void whenPaymentRequestIsSentThenBankResponseIsReturned(String cardNumber, boolean authorized) throws JsonProcessingException {
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String expiryDate = String.format("%02d/%d", expiryMonth, expiryYear);
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";

    BankRequest bankRequest = new BankRequest(cardNumber, expiryDate,
        currencyCode, amount, cvv);
    BankResponse expectedBankResponse = new BankResponse(authorized, "0bb07405");

    mockBankServer.expect(requestTo(MOCK_BANK_SERVER_BASE_URL + "/payments"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(mapper.writeValueAsString(bankRequest)))
        .andRespond(withSuccess(mapper.writeValueAsString(expectedBankResponse), MediaType.APPLICATION_JSON));

    BankResponse actualBankResponse = defaultAcquiringBankClient.processPayment(bankRequest);

    assertNotNull(actualBankResponse);
    assertEquals(expectedBankResponse, actualBankResponse);
    mockBankServer.verify();
  }

  @Test
  void whenBankServerIsUnavailableThenEventProcessingExceptionIsThrown()
      throws JsonProcessingException {
    String cardNumber = "1234567890123400";
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String expiryDate = String.format("%02d/%d", expiryMonth, expiryYear);
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";

    BankRequest bankRequest = new BankRequest(cardNumber, expiryDate,
        currencyCode, amount, cvv);

    mockBankServer.expect(requestTo(MOCK_BANK_SERVER_BASE_URL + "/payments"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(mapper.writeValueAsString(bankRequest)))
        .andRespond(withServiceUnavailable());

    AcquiringBankException e = assertThrows(AcquiringBankException.class, () -> defaultAcquiringBankClient.processPayment(bankRequest));

    assertTrue(e.getMessage().contains("503 Service Unavailable"));
    mockBankServer.verify();
  }

  @Test
  void whenBadPaymentRequestIsSentThenEventProcessingExceptionIsThrown()
      throws JsonProcessingException {
    String cardNumber = "";
    YearMonth nextYear = YearMonth.now().plusYears(1);
    int expiryMonth = nextYear.getMonthValue();
    int expiryYear = nextYear.getYear();
    String expiryDate = String.format("%02d/%d", expiryMonth, expiryYear);
    String currencyCode = "GBP";
    int amount = 1000;
    String cvv = "345";

    BankRequest bankRequest = new BankRequest(cardNumber, expiryDate,
        currencyCode, amount, cvv);

    mockBankServer.expect(requestTo(MOCK_BANK_SERVER_BASE_URL + "/payments"))
        .andExpect(method(HttpMethod.POST))
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(content().json(mapper.writeValueAsString(bankRequest)))
        .andRespond(withBadRequest());

    InvalidPaymentRequestException e = assertThrows(InvalidPaymentRequestException.class, () -> defaultAcquiringBankClient.processPayment(bankRequest));

    assertTrue(e.getMessage().contains("400 Bad Request"));
    mockBankServer.verify();
  }
}
