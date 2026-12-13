package com.checkout.payment.gateway.exception;

import com.checkout.payment.gateway.model.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@ControllerAdvice
public class CommonExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(CommonExceptionHandler.class);

  @ExceptionHandler(EventProcessingException.class)
  public ResponseEntity<ErrorResponse> handleException(EventProcessingException ex) {
    LOG.error("Exception happened: {}", ex.getMessage());
    return new ResponseEntity<>(new ErrorResponse("Page not found: " + ex.getMessage()),
        HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(InvalidPaymentRequestException.class)
  public ResponseEntity<ErrorResponse> handleException(InvalidPaymentRequestException ex) {
    LOG.warn("Bad Request: {}", ex.getMessage());
    return new ResponseEntity<>(new ErrorResponse("Rejected: Bad Request, " + ex.getMessage()),
        HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleException(HttpMessageNotReadableException ex) {
    LOG.warn("Invalid request format or field type: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ErrorResponse("Rejected: Invalid request format or field type, " + ex.getMessage()));
  }

  @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingPathVariableException.class})
  public ResponseEntity<ErrorResponse> handleException(Exception ex) {
    LOG.warn("Invalid Path parameter: {}", ex.getMessage());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(new ErrorResponse("Rejected: Invalid Path parameter, " + ex.getMessage()));
  }

  @ExceptionHandler(AcquiringBankException.class)
  public ResponseEntity<ErrorResponse> handleException(AcquiringBankException ex) {
    LOG.warn(ex.getMessage());
    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
        .body(new ErrorResponse(ex.getMessage()));
  }
}
