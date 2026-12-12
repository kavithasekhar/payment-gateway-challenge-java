package com.checkout.payment.gateway;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.GetPaymentResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.MountableFile;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
    properties = "logging.level.com.checkout.payment.gateway=DEBUG")
@Testcontainers
class PaymentGatewayAcquirerSimulatorE2ETest {

  private static final String BANK_SIMULATOR_IMAGE = "bbyars/mountebank:2.8.1";

  @Container
  private static final GenericContainer<?> BANK_SERVER =
      new GenericContainer<>(BANK_SIMULATOR_IMAGE)
          .withExposedPorts(8080, 8080)
          .withCopyFileToContainer(MountableFile.forHostPath("imposters"), "/imposters")
          .withCommand("--configfile /imposters/bank_simulator.ejs --allowInjection")
          .waitingFor(Wait.forListeningPort());

  @DynamicPropertySource
  static void registerSimulatorProperties(DynamicPropertyRegistry registry) {
    registry.add("acquiring-bank.base-url",
        () -> "http://" + BANK_SERVER.getHost() + ":" + BANK_SERVER.getMappedPort(8080));
  }

  @Autowired
  TestRestTemplate testRestTemplate;

  @Test
  void whenPaymentRequestIsSubmittedThenPaymentResponseWithIdAndStatusIsReturned() {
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

    ResponseEntity<PostPaymentResponse> postResponseEntity =
        testRestTemplate.postForEntity("/payments", postPaymentRequest, PostPaymentResponse.class);

    assertNotNull(postResponseEntity);
    assertEquals(HttpStatus.OK, postResponseEntity.getStatusCode());
    PostPaymentResponse actualPostResponse = postResponseEntity.getBody();

    assertNotNull(actualPostResponse);
    assertNotNull(actualPostResponse.id());
    assertEquals(getStatus(authorized), actualPostResponse.status());
    assertEquals(postPaymentRequest.getCardNumberLastFour(), actualPostResponse.cardNumberLastFour());
    assertEquals(expiryMonth, actualPostResponse.expiryMonth());
    assertEquals(expiryYear, actualPostResponse.expiryYear());
    assertEquals(currencyCode, actualPostResponse.currency());
    assertEquals(amount, actualPostResponse.amount());

    ResponseEntity<GetPaymentResponse> getResponseEntity =
        testRestTemplate.getForEntity("/payment/" + actualPostResponse.id(), GetPaymentResponse.class);

    assertNotNull(getResponseEntity);
    assertEquals(HttpStatus.OK, getResponseEntity.getStatusCode());
    GetPaymentResponse actualGetResponse = getResponseEntity.getBody();

    assertNotNull(actualGetResponse);
    assertNotNull(actualGetResponse.id());
    assertEquals(actualPostResponse.id(), actualGetResponse.id());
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
