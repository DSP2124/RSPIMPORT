package com.tuimportadoraRSP.importadoraRSP.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tuimportadoraRSP.importadoraRSP.dto.UsuarioRequestDTO;
import com.tuimportadoraRSP.importadoraRSP.dto.UsuarioResponseDTO;
import com.tuimportadoraRSP.importadoraRSP.model.Rol1;
import com.tuimportadoraRSP.importadoraRSP.model.Usuario1;
import com.tuimportadoraRSP.importadoraRSP.repository.RolRepository;
import com.tuimportadoraRSP.importadoraRSP.repository.UsuarioRepository;
import com.tuimportadoraRSP.importadoraRSP.service.UsuarioService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService, UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring Security llama a este método en cada login
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario1 usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        if (!usuario.isActivo()) {
            throw new UsernameNotFoundException("Usuario inactivo: " + username);
        }

        // Mapeamos los roles directamente asegurando el formato limpio en mayúsculas.
        // Dado que en tu Base de Datos ya vienen como "ROLE_ADMIN", "ROLE_ALMACEN",
        // pasará el texto idéntico y limpio hacia el contexto de seguridad.
        List<SimpleGrantedAuthority> authorities = usuario.getRoles().stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre().toUpperCase().trim()))
                .toList();

        return new User(usuario.getUsername(), usuario.getPassword(), authorities);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        return toDTO(usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id)));
    }

    @Override
    @Transactional
    public UsuarioResponseDTO crear(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("El username ya está en uso: " + dto.getUsername());
        }
        if (usuarioRepository.existsByCorreo(dto.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado: " + dto.getCorreo());
        }
        Set<Rol1> roles = dto.getRolIds().stream()
                .map(rolId -> rolRepository.findById(rolId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + rolId)))
                .collect(Collectors.toSet());

        Usuario1 usuario = Usuario1.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .nombreCompleto(dto.getNombreCompleto())
                .correo(dto.getCorreo())
                .activo(true)
                .roles(roles)
                .build();

        return toDTO(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void desactivar(Long id) {
        Usuario1 usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private UsuarioResponseDTO toDTO(Usuario1 u) {
        return UsuarioResponseDTO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nombreCompleto(u.getNombreCompleto())
                .correo(u.getCorreo())
                .activo(u.isActivo())
                .roles(u.getRoles().stream().map(Rol1::getNombre).collect(Collectors.toSet()))
                .build();
    }
}
