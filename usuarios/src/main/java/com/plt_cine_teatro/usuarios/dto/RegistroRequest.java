package com.plt_cine_teatro.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Mismas reglas que utils/validations.js del frontend. */
public class RegistroRequest {

  @NotBlank(message = "El nombre es obligatorio")
  @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
  private String nombre;

  @NotBlank(message = "El correo es obligatorio")
  @Pattern(
      regexp = "(?i)^[a-z0-9._%+-]+@(gmail\\.com|duocuc\\.cl|hotmail\\.com|outlook\\.com|yahoo\\.com)$",
      message = "Correo no permitido (@gmail.com, @duocuc.cl, @hotmail.com, @outlook.com, @yahoo.com)")
  private String email;

  @NotBlank(message = "La contraseña es obligatoria")
  @Size(min = 6, max = 72, message = "La contraseña debe tener entre 6 y 72 caracteres")
  private String password;

  public RegistroRequest() {}

  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }
}
