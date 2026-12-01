package com.plt_cine_teatro.usuarios.repository;

import com.plt_cine_teatro.usuarios.model.Rol;
import com.plt_cine_teatro.usuarios.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
  Optional<Usuario> findByEmail(String email);

  boolean existsByEmail(String email);

  boolean existsByEmailAndIdNot(String email, Long id);

  List<Usuario> findByActivoTrueOrderByIdAsc();

  long countByRolAndActivoTrue(Rol rol);
}
