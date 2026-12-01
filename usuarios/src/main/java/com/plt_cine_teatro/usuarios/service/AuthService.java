package com.plt_cine_teatro.usuarios.service;

import com.plt_cine_teatro.usuarios.dto.AuthResponse;
import com.plt_cine_teatro.usuarios.dto.LoginRequest;
import com.plt_cine_teatro.usuarios.dto.RegistroRequest;
import com.plt_cine_teatro.usuarios.dto.UsuarioResponse;
import com.plt_cine_teatro.usuarios.exception.ApiException;
import com.plt_cine_teatro.usuarios.model.Rol;
import com.plt_cine_teatro.usuarios.model.Usuario;
import com.plt_cine_teatro.usuarios.repository.UsuarioRepository;
import com.plt_cine_teatro.usuarios.security.JwtService;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de autenticación (lo que antes hacía auth.js en el navegador):
 * verificar email, crear usuario, validar credenciales y generar tokens.
 */
@Service
public class AuthService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  // Inyección de dependencias por constructor (recomendado)
  public AuthService(
      UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Transactional
  public AuthResponse registrar(RegistroRequest request) {
    String email = normalizar(request.getEmail());

    // 1. Verificar si el email ya está registrado (409 Conflict)
    if (usuarioRepository.existsByEmail(email)) {
      throw new ApiException(409, "El email ya está registrado");
    }

    // 2. Crear la entidad Usuario
    Usuario usuario = new Usuario();
    usuario.setNombre(request.getNombre().trim());
    usuario.setEmail(email);

    // 3. Hashear la contraseña (NUNCA guardar en texto plano)
    usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));

    // 4. Rol por defecto
    usuario.setRol(Rol.USER);
    usuario.setActivo(true);

    // 5. Guardar y 6. generar tokens
    return respuesta(usuarioRepository.save(usuario));
  }

  @Transactional(readOnly = true)
  public AuthResponse login(LoginRequest request) {
    // Mismo mensaje para "no existe" y "clave incorrecta": no revela qué correos existen
    Usuario usuario =
        usuarioRepository
            .findByEmail(normalizar(request.getEmail()))
            .orElseThrow(() -> new ApiException(401, "Credenciales inválidas"));

    if (!usuario.isActivo()) {
      throw new ApiException(403, "La cuenta está desactivada");
    }
    if (!passwordEncoder.matches(request.getPassword(), usuario.getPasswordHash())) {
      throw new ApiException(401, "Credenciales inválidas");
    }
    return respuesta(usuario);
  }

  /** Cambia un refresh token válido por un par de tokens nuevo. */
  @Transactional(readOnly = true)
  public AuthResponse refrescar(String refreshToken) {
    Long id = jwtService.idDesdeRefresh(refreshToken);
    Usuario usuario =
        usuarioRepository
            .findById(id)
            .filter(Usuario::isActivo)
            .orElseThrow(() -> new ApiException(401, "La cuenta no está activa."));
    return respuesta(usuario);
  }

  @Transactional(readOnly = true)
  public UsuarioResponse me(Long id) {
    return usuarioRepository
        .findById(id)
        .filter(Usuario::isActivo)
        .map(UsuarioResponse::new)
        .orElseThrow(() -> new ApiException(401, "La cuenta no está activa."));
  }

  private AuthResponse respuesta(Usuario usuario) {
    return new AuthResponse(
        jwtService.generarAccessToken(usuario),
        jwtService.generarRefreshToken(usuario),
        new UsuarioResponse(usuario));
  }

  static String normalizar(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }
}
