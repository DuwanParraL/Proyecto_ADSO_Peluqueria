package com.sena.adso.peluqueria.adso.servicios;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.TokensRecuperacionEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.TokensRecuperacionRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@Service
public class RecuperacionPasswordService {

    private static final int MINUTOS_EXPIRACION = 15;

    private final UsuariosRepository usuariosRepository;
    private final UsuariosServices usuariosServices;
    private final TokensRecuperacionRepository tokensRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String mailUsername;
    private final String mailPassword;
    private final SecureRandom secureRandom = new SecureRandom();

    public RecuperacionPasswordService(
            UsuariosRepository usuariosRepository,
            UsuariosServices usuariosServices,
            TokensRecuperacionRepository tokensRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider,
            @Value("${spring.mail.username:}") String mailUsername,
            @Value("${spring.mail.password:}") String mailPassword) {
        this.usuariosRepository = usuariosRepository;
        this.usuariosServices = usuariosServices;
        this.tokensRepository = tokensRepository;
        this.mailSenderProvider = mailSenderProvider;
        this.mailUsername = mailUsername == null ? "" : mailUsername.trim();
        this.mailPassword = mailPassword == null ? "" : mailPassword.trim();
    }

    public String solicitarRecuperacion(String identificador) {
        if (identificador == null || identificador.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes ingresar tu usuario o correo electrónico.");
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailUsername.isBlank() || mailPassword.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de correo SMTP no está configurado en el servidor. Define MAIL_USERNAME y MAIL_PASSWORD con una Contraseña de Aplicación de Google.");
        }

        UsuariosEntity usuario = usuariosRepository.findByUserOrCorreo(identificador.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "No se encontró ninguna cuenta asociada a ese usuario o correo electrónico."));

        if (usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La cuenta encontrada no tiene un correo electrónico registrado.");
        }

        List<TokensRecuperacionEntity> previos = tokensRepository.findByIdUsuarioAndUsadoFalse(usuario.getId());
        for (TokensRecuperacionEntity tokenPrevio : previos) {
            tokenPrevio.setUsado(true);
        }
        if (!previos.isEmpty()) {
            tokensRepository.saveAll(previos);
        }

        String codigo = String.format("%06d", secureRandom.nextInt(1_000_000));
        LocalDateTime ahora = LocalDateTime.now();

        TokensRecuperacionEntity token = new TokensRecuperacionEntity();
        token.setIdUsuario(usuario.getId());
        token.setCodigo(codigo);
        token.setFechaCreacion(ahora);
        token.setFechaExpiracion(ahora.plusMinutes(MINUTOS_EXPIRACION));
        token.setUsado(false);
        token = tokensRepository.save(token);

        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(mailUsername);
            mensaje.setTo(usuario.getCorreo());
            mensaje.setSubject("Urban Look - Código de recuperación de contraseña");
            mensaje.setText("Hola " + usuario.getNombre() + ",\n\n"
                    + "Recibimos una solicitud para restablecer la contraseña de tu cuenta (@" + usuario.getUser() + ") en Urban Look.\n\n"
                    + "Tu código temporal de verificación es: " + codigo + "\n"
                    + "Este código vence en " + MINUTOS_EXPIRACION + " minutos.\n\n"
                    + "Si no realizaste esta solicitud, puedes ignorar este mensaje.\n\n"
                    + "Urban Look Barbería");
            mailSender.send(mensaje);
        } catch (MailException ex) {
            token.setUsado(true);
            tokensRepository.save(token);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo enviar el correo de recuperación. Verifica la configuración SMTP de Gmail (MAIL_USERNAME y MAIL_PASSWORD).");
        }

        return "Se envió un código de verificación de 6 dígitos al correo " + enmascararCorreo(usuario.getCorreo()) + ".";
    }

    public String restablecerPassword(String identificador, String codigo, String nuevaPassword) {
        if (identificador == null || identificador.isBlank()
                || codigo == null || codigo.isBlank()
                || nuevaPassword == null || nuevaPassword.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Debes completar usuario/correo, código de verificación y la nueva contraseña.");
        }

        if (nuevaPassword.length() < 4) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La nueva contraseña debe tener al menos 4 caracteres.");
        }

        UsuariosEntity usuario = usuariosRepository.findByUserOrCorreo(identificador.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No se encontró la cuenta indicada."));

        TokensRecuperacionEntity token = tokensRepository
                .findTopByIdUsuarioAndCodigoOrderByIdDesc(usuario.getId(), codigo.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El código de verificación es inválido."));

        if (Boolean.TRUE.equals(token.getUsado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Este código ya fue utilizado. Solicita uno nuevo.");
        }

        if (token.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            token.setUsado(true);
            tokensRepository.save(token);
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "El código ha expirado (vigencia máxima de 15 minutos). Solicita uno nuevo.");
        }

        usuariosServices.actualizarPassword(usuario.getId(), nuevaPassword);
        token.setUsado(true);
        tokensRepository.save(token);

        return "Tu contraseña se actualizó correctamente. Ya puedes iniciar sesión.";
    }

    private String enmascararCorreo(String correo) {
        int arroba = correo.indexOf('@');
        if (arroba <= 1) {
            return "***" + (arroba >= 0 ? correo.substring(arroba) : "");
        }
        return correo.charAt(0) + "***" + correo.substring(arroba);
    }
}
