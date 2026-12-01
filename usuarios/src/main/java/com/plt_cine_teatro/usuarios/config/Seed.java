package com.plt_cine_teatro.usuarios.config;

import com.plt_cine_teatro.usuarios.model.Rol;
import com.plt_cine_teatro.usuarios.model.Usuario;
import com.plt_cine_teatro.usuarios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Crea la cuenta de administrador inicial si todavía no existe. */
@Configuration
public class Seed {

  @Bean
  CommandLineRunner cargarAdmin(
      UsuarioRepository repo,
      PasswordEncoder encoder,
      @Value("${app.admin-email}") String email,
      @Value("${app.admin-password}") String password) {
    return args -> {
      if (!repo.existsByEmail(email)) {
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setEmail(email);
        admin.setPasswordHash(encoder.encode(password));
        admin.setRol(Rol.ADMIN);
        repo.save(admin);
      }
    };
  }
}
