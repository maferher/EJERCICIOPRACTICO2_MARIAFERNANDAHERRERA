package com.luciernaga.cine.service;

import com.luciernaga.cine.domain.Rol;
import com.luciernaga.cine.domain.Usuario;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author mafer
 */
public interface UsuarioService {

    public List<Usuario> getUsuarios();

    public Optional<Usuario> getUsuario(Long id);

    public List<Rol> getRoles();

    public void registrar(Usuario usuario);

    public void guardar(Usuario usuario);

    public void desactivar(Long id, String emailSesion);
}
