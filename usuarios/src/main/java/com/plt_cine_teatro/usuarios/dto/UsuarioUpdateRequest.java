package com.plt_cine_teatro.usuarios.dto;

import com.plt_cine_teatro.usuarios.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Edición por un administrador. */
public record UsuarioUpdateRequest(
    @NotBlank @Size(min = 2, max = 100) String nombre,
    @NotBlank @Email String email,
    @NotNull Rol rol) {}
