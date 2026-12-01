package com.plt_cine_teatro.usuarios;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

  @Autowired MockMvc mvc;
  @Autowired ObjectMapper json;

  private String registrar(String nombre, String email, String pass) throws Exception {
    String body = json.writeValueAsString(java.util.Map.of("nombre", nombre, "email", email, "password", pass));
    String res =
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.usuario.passwordHash").doesNotExist())
            .andReturn().getResponse().getContentAsString();
    return json.readTree(res).get("accessToken").asText();
  }

  private String loginAdmin() throws Exception {
    String res =
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"admin@duocuc.cl\",\"password\":\"Admin1234!\"}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
    JsonNode n = json.readTree(res);
    return n.get("accessToken").asText();
  }

  @Test
  void registroYMe() throws Exception {
    String token = registrar("Ana Pérez", "ana@gmail.com", "secreto1");
    mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("ana@gmail.com"))
        .andExpect(jsonPath("$.rol").value("USER"));
  }

  @Test
  void correoDuplicadoDevuelve409() throws Exception {
    registrar("Beto", "beto@gmail.com", "secreto1");
    mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Beto\",\"email\":\"BETO@gmail.com\",\"password\":\"secreto1\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void dominioNoPermitidoDevuelve400() throws Exception {
    mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
            .content("{\"nombre\":\"Cami\",\"email\":\"cami@otro.com\",\"password\":\"secreto1\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.campos.email").exists());
  }

  @Test
  void loginIncorrectoDevuelve401() throws Exception {
    mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"admin@duocuc.cl\",\"password\":\"mala-clave\"}"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void sinTokenDevuelve401() throws Exception {
    mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
  }

  @Test
  void usuarioNormalNoAccedeAUsuariosAdmin() throws Exception {
    String token = registrar("Dani", "dani@gmail.com", "secreto1");
    mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  @Test
  void adminListaYNoPuedeEliminarseASiMismo() throws Exception {
    String token = loginAdmin();
    mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].email").value("admin@duocuc.cl"));
    mvc.perform(delete("/api/usuarios/1").header("Authorization", "Bearer " + token))
        .andExpect(status().isConflict());
  }

  @Test
  void refreshTokenRenuevaYNoSirveComoAccessToken() throws Exception {
    String body = "{\"nombre\":\"Eli\",\"email\":\"eli@gmail.com\",\"password\":\"secreto1\"}";
    String res = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
    String refresh = json.readTree(res).get("refreshToken").asText();

    mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
            .content("{\"refreshToken\":\"" + refresh + "\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accessToken").exists());

    mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + refresh))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void jwksEsPublico() throws Exception {
    mvc.perform(get("/api/auth/jwks"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.keys[0].kty").value("RSA"))
        .andExpect(jsonPath("$.keys[0].d").doesNotExist());
  }
}
