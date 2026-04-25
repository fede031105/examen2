package com.upiiiz.examen2.services;

import com.upiiiz.examen2.entities.Usuario;
import com.upiiiz.examen2.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Herramienta inyectada para mandar correos
    @Autowired
    private JavaMailSender mailSender;

    public Usuario registrarUsuario(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public boolean verificarLogin(String email, String password) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByEmail(email);
        if (usuarioEncontrado.isPresent()) {
            Usuario user = usuarioEncontrado.get();
            return user.getPassword().equals(password);
        }
        return false;
    }

    // NUEVO MÉTODO: Recuperar Contraseña
    public boolean enviarPasswordPorCorreo(String email) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByEmail(email);

        if (usuarioEncontrado.isPresent()) {
            Usuario user = usuarioEncontrado.get();

            // Armamos el correo electrónico
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(user.getEmail());
            mensaje.setSubject("Recuperación de Contraseña - Sistema Clínico");
            mensaje.setText("Hola " + user.getNombre() + ",\n\n" +
                    "Has solicitado recuperar tu acceso.\n" +
                    "Tu contraseña actual es: " + user.getPassword() + "\n\n" +
                    "Saludos,\nEl equipo del Consultorio Médico.");

            // Lo enviamos
            mailSender.send(mensaje);
            return true;
        }
        return false; // Retorna falso si el correo no existe en la base de datos
    }
}