package com.plt_cine_teatro.gateway.config;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/** El gateway solo enruta y aplica CORS. No tiene base de datos ni valida reglas de negocio. */
@Configuration
public class RoutesConfig {

  @Bean
  RouteLocator routes(
      RouteLocatorBuilder b,
      @Value("${app.usuarios-url}") String usuarios,
      @Value("${app.contenido-url}") String contenido,
      @Value("${app.comunidad-url}") String comunidad,
      @Value("${app.entradas-url}") String entradas) {
    return b.routes()
        .route("usuarios", r -> r.path("/api/auth/**", "/api/usuarios/**").uri(usuarios))
        .route("contenido", r -> r.path("/api/v1/contenidos/**").uri(contenido))
        .route("comunidad", r -> r.path("/api/v1/comunidad/**").uri(comunidad))
        .route("entradas", r -> r.path("/api/entradas/**").uri(entradas))
        .route("docs-usuarios", r -> r.path("/openapi/usuarios").filters(f -> f.setPath("/v3/api-docs")).uri(usuarios))
        .build();
  }

  @Bean
  CorsWebFilter cors(@Value("${app.allowed-origins}") String origins) {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOrigins(Arrays.asList(origins.split(",")));
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    c.setAllowedHeaders(List.of("Content-Type", "Authorization", "Idempotency-Key", "X-Requested-With"));
    c.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", c);
    return new CorsWebFilter(source);
  }
}
