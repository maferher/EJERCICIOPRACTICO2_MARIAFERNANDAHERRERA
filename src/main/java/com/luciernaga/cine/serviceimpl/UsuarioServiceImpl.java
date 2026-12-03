package com.luciernaga.cine.serviceimpl;

import com.luciernaga.cine.domain.Rol;
import com.luciernaga.cine.domain.Usuario;
import com.luciernaga.cine.repository.RolRepository;
import com.luciernaga.cine.repository.UsuarioRepository;
import com.luciernaga.cine.service.UsuarioService;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author mafer
 */
@Service
public class UsuarioServiceImpl implements UsuarioService {

    private static final String ROL_PUBLICO = "USUARIO";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
            RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional
    public void registrar(Usuario usuario) {
        String correo = usuario.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(correo)) {
            throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
        }
        validarClave(usuario.getPassword());
        Rol rolPublico = rolRepository.findByNombre(ROL_PUBLICO)
                .orElseThrow(() -> new IllegalStateException("No existe el rol USUARIO."));
        usuario.setId(null);
        usuario.setEmail(correo);
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(true);
        usuario.setRol(rolPublico);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void guardar(Usuario usuario) {
        String correo = usuario.getEmail().trim().toLowerCase();
        if (usuario.getRol() == null || usuario.getRol().getId() == null) {
            throw new IllegalArgumentException("Debe seleccionar un rol.");
        }
        Rol rolElegido = rolRepository.findById(usuario.getRol().getId())
                .orElseThrow(() -> new IllegalArgumentException("El rol seleccionado no existe."));
        if (usuario.getId() == null) {
            if (usuarioRepository.existsByEmail(correo)) {
                throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
            }
            validarClave(usuario.getPassword());
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        } else {
            Usuario actual = usuarioRepository.findById(usuario.getId())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
            if (usuarioRepository.existsByEmailAndIdNot(correo, usuario.getId())) {
                throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
            }
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                usuario.setPassword(actual.getPassword());
            } else {
                validarClave(usuario.getPassword());
                usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
        }
        usuario.setEmail(correo);
        usuario.setNombre(usuario.getNombre().trim());
        usuario.setRol(rolElegido);
        usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void desactivar(Long id, String emailSesion) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));
        if (usuario.getEmail().equalsIgnoreCase(emailSesion)) {
            throw new IllegalStateException("No puede desactivar su propia cuenta.");
        }
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
    }
}
