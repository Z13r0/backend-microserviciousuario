package com.plt_cine_teatro.usuarios.dto;

import com.plt_cine_teatro.usuarios.model.Rol;
import com.plt_cine_teatro.usuarios.model.Usuario;

/** Lo que ve React. No incluye passwordHash. */
public class UsuarioResponse {

  private Long id;
  private String nombre;
  private String email;
  private Rol rol;

  public UsuarioResponse() {}

  public UsuarioResponse(Usuario u) {
    this.id = u.getId();
    this.nombre = u.getNombre();
    this.email = u.getEmail();
    this.rol = u.getRol();
  }

  public Long getId() { return id; }
  public String getNombre() { return nombre; }
  public String getEmail() { return email; }
  public Rol getRol() { return rol; }
}
