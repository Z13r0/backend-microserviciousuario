package com.plt_cine_teatro.usuarios.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Convierte excepciones en respuestas JSON uniformes. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  public record ErrorBody(Instant timestamp, int status, String mensaje, Map<String, String> campos) {}

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorBody> dominio(ApiException e) {
    return ResponseEntity.status(e.getStatus())
        .body(new ErrorBody(Instant.now(), e.getStatus(), e.getMessage(), Map.of()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorBody> validacion(MethodArgumentNotValidException e) {
    Map<String, String> campos = new LinkedHashMap<>();
    e.getBindingResult().getFieldErrors().forEach(f -> campos.putIfAbsent(f.getField(), f.getDefaultMessage()));
    return ResponseEntity.badRequest()
        .body(new ErrorBody(Instant.now(), 400, "Revisa los campos del formulario.", campos));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorBody> duplicado(DataIntegrityViolationException e) {
    return ResponseEntity.status(409)
        .body(new ErrorBody(Instant.now(), 409, "El registro ya existe o está siendo utilizado.", Map.of()));
  }

  @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
  public ResponseEntity<ErrorBody> formato(Exception e) {
    return ResponseEntity.badRequest()
        .body(new ErrorBody(Instant.now(), 400, "Formato de solicitud inválido.", Map.of()));
  }
}
