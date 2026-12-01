package com.plt_cine_teatro.usuarios.controller;

import com.plt_cine_teatro.usuarios.dto.AuthResponse;
import com.plt_cine_teatro.usuarios.dto.LoginRequest;
import com.plt_cine_teatro.usuarios.dto.RefreshRequest;
import com.plt_cine_teatro.usuarios.dto.RegistroRequest;
import com.plt_cine_teatro.usuarios.dto.UsuarioResponse;
import com.plt_cine_teatro.usuarios.security.JwtKeys;
import com.plt_cine_teatro.usuarios.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService service;
  private final JwtKeys keys;

  public AuthController(AuthService service, JwtKeys keys) {
    this.service = service;
    this.keys = keys;
  }

  @PostMapping("/registro")
  @ResponseStatus(HttpStatus.CREATED)
  public AuthResponse registro(@Valid @RequestBody RegistroRequest request) {
    return service.registrar(request);
  }

  @PostMapping("/login")
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return service.login(request);
  }

  @PostMapping("/refresh")
  public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
    return service.refrescar(request.getRefreshToken());
  }

  @GetMapping("/me")
  public UsuarioResponse me(@AuthenticationPrincipal Jwt jwt) {
    return service.me(Long.valueOf(jwt.getSubject()));
  }

  /** Clave pública para que los demás microservicios validen los tokens. */
  @GetMapping("/jwks")
  public Map<String, Object> jwks() {
    return keys.publicJwks();
  }
}
