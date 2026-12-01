package com.plt_cine_teatro.usuarios.service;

import com.plt_cine_teatro.usuarios.dto.RegistroRequest;
import com.plt_cine_teatro.usuarios.dto.UsuarioResponse;
import com.plt_cine_teatro.usuarios.dto.UsuarioUpdateRequest;
import com.plt_cine_teatro.usuarios.exception.ApiException;
import com.plt_cine_teatro.usuarios.model.Rol;
import com.plt_cine_teatro.usuarios.model.Usuario;
import com.plt_cine_teatro.usuarios.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Administración de usuarios (solo ADMIN). La eliminación es lógica: activo = false. */
@Service
public class UsuarioService {

  private final UsuarioRepository repo;
  private final PasswordEncoder passwords;

  public UsuarioService(UsuarioRepository repo, PasswordEncoder passwords) {
    this.repo = repo;
    this.passwords = passwords;
  }

  @Transactional(readOnly = true)
  public List<UsuarioResponse> listar() {
    return repo.findByActivoTrueOrderByIdAsc().stream().map(UsuarioResponse::new).toList();
  }

  @Transactional(readOnly = true)
  public UsuarioResponse obtener(Long id) {
    return new UsuarioResponse(buscar(id));
  }

  @Transactional
  public UsuarioResponse crear(RegistroRequest r) {
    String email = AuthService.normalizar(r.getEmail());
    if (repo.existsByEmail(email)) throw new ApiException(409, "Este correo ya está registrado.");
    Usuario u = new Usuario();
    u.setNombre(r.getNombre().trim());
    u.setEmail(email);
    u.setPasswordHash(passwords.encode(r.getPassword()));
    return new UsuarioResponse(repo.save(u));
  }

  @Transactional
  public UsuarioResponse editar(Long id, UsuarioUpdateRequest e) {
    Usuario u = buscar(id);
    String email = AuthService.normalizar(e.email());
    if (repo.existsByEmailAndIdNot(email, id)) throw new ApiException(409, "Ese correo ya está en uso.");
    if (u.getRol() == Rol.ADMIN && e.rol() != Rol.ADMIN && repo.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
      throw new ApiException(409, "Debe existir al menos un administrador.");
    }
    u.setNombre(e.nombre().trim());
    u.setEmail(email);
    u.setRol(e.rol());
    return new UsuarioResponse(repo.save(u));
  }

  @Transactional
  public void eliminar(Long id, String actorId) {
    Usuario u = buscar(id);
    if (id.toString().equals(actorId)) throw new ApiException(409, "No puedes desactivar tu propia cuenta.");
    if (u.getRol() == Rol.ADMIN && repo.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
      throw new ApiException(409, "No puedes eliminar al último administrador.");
    }
    u.setActivo(false);
    repo.save(u);
  }

  private Usuario buscar(Long id) {
    return repo.findById(id)
        .filter(Usuario::isActivo)
        .orElseThrow(() -> new ApiException(404, "Usuario no encontrado."));
  }
}
