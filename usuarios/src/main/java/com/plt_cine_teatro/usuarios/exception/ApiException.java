package com.plt_cine_teatro.usuarios.exception;

/** Error de negocio conocido: lleva el estado HTTP que se devolverá. */
public class ApiException extends RuntimeException {
  private final int status;

  public ApiException(int status, String message) {
    super(message);
    this.status = status;
  }

  public int getStatus() { return status; }
}
