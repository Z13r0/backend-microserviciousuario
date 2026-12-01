package com.plt_cine_teatro.usuarios.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import com.plt_cine_teatro.usuarios.exception.ApiException;
import com.plt_cine_teatro.usuarios.model.Usuario;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

/** Genera y valida los tokens JWT (RS256). Access token corto, refresh token largo. */
@Service
public class JwtService {

  public static final String TIPO = "tipo";
  public static final String ACCESS = "access";
  public static final String REFRESH = "refresh";

  private final JwtEncoder encoder;
  private final JwtDecoder decoder;
  private final String issuer;
  private final String audience;
  private final long accessSegundos;
  private final long refreshDias;

  public JwtService(
      JwtKeys keys,
      @Value("${app.issuer}") String issuer,
      @Value("${app.audience}") String audience,
      @Value("${app.access-seconds}") long accessSegundos,
      @Value("${app.refresh-days}") long refreshDias) {
    this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<SecurityContext>(new JWKSet(keys.rsaKey())));
    try {
      NimbusJwtDecoder d = NimbusJwtDecoder.withPublicKey(keys.rsaKey().toRSAPublicKey()).build();
      d.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
      this.decoder = d;
    } catch (com.nimbusds.jose.JOSEException e) {
      throw new IllegalStateException(e);
    }
    this.issuer = issuer;
    this.audience = audience;
    this.accessSegundos = accessSegundos;
    this.refreshDias = refreshDias;
  }

  public String generarAccessToken(Usuario u) {
    return firmar(u, ACCESS, Duration.ofSeconds(accessSegundos));
  }

  public String generarRefreshToken(Usuario u) {
    return firmar(u, REFRESH, Duration.ofDays(refreshDias));
  }

  /** Valida un refresh token y devuelve el id del usuario (subject). */
  public Long idDesdeRefresh(String token) {
    try {
      Jwt jwt = decoder.decode(token);
      if (!REFRESH.equals(jwt.getClaimAsString(TIPO))) {
        throw new ApiException(401, "Token de renovación inválido.");
      }
      return Long.valueOf(jwt.getSubject());
    } catch (ApiException e) {
      throw e;
    } catch (Exception e) {
      throw new ApiException(401, "La sesión expiró. Inicia sesión nuevamente.");
    }
  }

  private String firmar(Usuario u, String tipo, Duration vida) {
    Instant ahora = Instant.now();
    JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .issuer(issuer)
            .subject(u.getId().toString())
            .audience(List.of(audience))
            .issuedAt(ahora)
            .expiresAt(ahora.plus(vida))
            .claim(TIPO, tipo)
            .claim("roles", List.of(u.getRol().name()))
            .claim("email", u.getEmail())
            .claim("nombre", u.getNombre())
            .build();
    return encoder
        .encode(JwtEncoderParameters.from(JwsHeader.with(SignatureAlgorithm.RS256).build(), claims))
        .getTokenValue();
  }
}
