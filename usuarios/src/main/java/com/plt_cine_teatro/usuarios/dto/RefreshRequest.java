package com.plt_cine_teatro.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public class RefreshRequest {

  @NotBlank(message = "El refresh token es obligatorio")
  private String refreshToken;

  public RefreshRequest() {}

  public String getRefreshToken() { return refreshToken; }
  public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}
