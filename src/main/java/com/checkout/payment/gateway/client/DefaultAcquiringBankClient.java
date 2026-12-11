package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class DefaultAcquiringBankClient implements AcquiringBankClient {

  private static final Logger LOG = LoggerFactory.getLogger(DefaultAcquiringBankClient.class);

  private final RestTemplate restTemplate;
  private final String paymentsUrl;

  public DefaultAcquiringBankClient(RestTemplate restTemplate, @Value("${acquiring-bank.base-url}") String baseUrl) {
    this.restTemplate = restTemplate;
    this.paymentsUrl = baseUrl + "/payments";
  }

  @Override
  public BankResponse processPayment(BankRequest bankRequest) {

    try {
      ResponseEntity<BankResponse> response = restTemplate.postForEntity(paymentsUrl, bankRequest,
          BankResponse.class);
      return response.getBody();
    } catch (RestClientException e) {
      LOG.error("Acquiring Bank Error", e);
      throw new EventProcessingException(
          "Acquiring Bank Error" + e.getMessage());
    }

  }
}
