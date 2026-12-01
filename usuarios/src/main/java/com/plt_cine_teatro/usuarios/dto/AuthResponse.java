package com.plt_cine_teatro.usuarios.dto;

public class AuthResponse {

  private String accessToken;
  private String refreshToken;
  private String tokenType = "Bearer";
  private UsuarioResponse usuario;

  public AuthResponse() {}

  public AuthResponse(String accessToken, String refreshToken, UsuarioResponse usuario) {
    this.accessToken = accessToken;
    this.refreshToken = refreshToken;
    this.usuario = usuario;
  }

  public String getAccessToken() { return accessToken; }
  public String getRefreshToken() { return refreshToken; }
  public String getTokenType() { return tokenType; }
  public UsuarioResponse getUsuario() { return usuario; }
}
