package com.checkout.payment.gateway.client;

import com.checkout.payment.gateway.exception.AcquiringBankException;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.exception.InvalidPaymentRequestException;
import com.checkout.payment.gateway.model.BankRequest;
import com.checkout.payment.gateway.model.BankResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.Objects;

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
    Objects.requireNonNull(bankRequest);

    LOG.debug("Contacting Acquiring Bank: {}", bankRequest);

    try {
      ResponseEntity<BankResponse> bankResponseEntity = restTemplate.postForEntity(paymentsUrl, bankRequest,
          BankResponse.class);
      BankResponse bankResponse = bankResponseEntity.getBody();

      if(bankResponse == null) {
        LOG.error("Acquiring Bank returned empty response: httpStatus={}", bankResponseEntity.getStatusCode());
        throw new AcquiringBankException("Acquiring Bank returned empty response");
      }

      LOG.info("Acquiring Bank Responded: httpStatus={}, bankResponse={}",
          bankResponseEntity.getStatusCode(), bankResponse);
      return bankResponse;
    } catch(HttpClientErrorException e) {
      LOG.error("Acquiring Bank rejected payment request: ", e);
      throw new InvalidPaymentRequestException(
          "Acquiring Bank rejected payment request: " + e.getMessage());
    } catch(RestClientException e) {
      LOG.error("Acquiring Bank Error: ", e);
      throw new AcquiringBankException(
          "Acquiring Bank Error: " + e.getMessage());
    }

  }

}
