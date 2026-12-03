package com.luciernaga.cine.repository;

import com.luciernaga.cine.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 *
 * @author mafer
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    public Optional<Usuario> findByEmail(String email);

    public boolean existsByEmail(String email);

    public boolean existsByEmailAndIdNot(String email, Long id);

    public List<Usuario> findAllByOrderByNombreAsc();
}
