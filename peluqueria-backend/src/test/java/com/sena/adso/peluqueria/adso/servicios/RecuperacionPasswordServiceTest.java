package com.sena.adso.peluqueria.adso.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.sena.adso.peluqueria.adso.configuracion.ApiException;
import com.sena.adso.peluqueria.adso.entidades.TokensRecuperacionEntity;
import com.sena.adso.peluqueria.adso.entidades.UsuariosEntity;
import com.sena.adso.peluqueria.adso.repositorios.TokensRecuperacionRepository;
import com.sena.adso.peluqueria.adso.repositorios.UsuariosRepository;

@ExtendWith(MockitoExtension.class)
class RecuperacionPasswordServiceTest {

    @Mock
    private UsuariosRepository usuariosRepository;

    @Mock
    private UsuariosServices usuariosServices;

    @Mock
    private TokensRecuperacionRepository tokensRepository;

    @Mock
    private ObjectProvider<JavaMailSender> mailSenderProvider;

    @Test
    void solicitarRecuperacionDevuelveErrorControladoSiFaltaSmtp() {
        RecuperacionPasswordService service = new RecuperacionPasswordService(
                usuariosRepository, usuariosServices, tokensRepository, mailSenderProvider, "", "");

        ApiException ex = assertThrows(ApiException.class,
                () -> service.solicitarRecuperacion("cliente@gmail.com"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }

    @Test
    void solicitarRecuperacionGuardaToken6DigitosYEnviaCorreo() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        when(mailSenderProvider.getIfAvailable()).thenReturn(mailSender);

        UsuariosEntity usuario = new UsuariosEntity();
        usuario.setId(4);
        usuario.setNombre("Juan");
        usuario.setUser("juan_u");
        usuario.setCorreo("juan@gmail.com");

        when(usuariosRepository.findByUserOrCorreo("juan_u")).thenReturn(Optional.of(usuario));
        when(tokensRepository.findByIdUsuarioAndUsadoFalse(4)).thenReturn(List.of());
        when(tokensRepository.save(any(TokensRecuperacionEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        RecuperacionPasswordService service = new RecuperacionPasswordService(
                usuariosRepository, usuariosServices, tokensRepository, mailSenderProvider,
                "sistema@gmail.com", "app_pass");

        String mensaje = service.solicitarRecuperacion("juan_u");

        ArgumentCaptor<TokensRecuperacionEntity> tokenCaptor = ArgumentCaptor.forClass(TokensRecuperacionEntity.class);
        verify(tokensRepository).save(tokenCaptor.capture());
        TokensRecuperacionEntity guardado = tokenCaptor.getValue();

        assertEquals(6, guardado.getCodigo().length());
        assertFalse(Boolean.TRUE.equals(guardado.getUsado()));
        assertTrue(guardado.getFechaExpiracion().isAfter(LocalDateTime.now().plusMinutes(10)));
        verify(mailSender).send(any(SimpleMailMessage.class));
        assertFalse(mensaje.contains(guardado.getCodigo()));
    }

    @Test
    void restablecerPasswordValidaExpiracionYMarcaUsado() {
        UsuariosEntity usuario = new UsuariosEntity();
        usuario.setId(9);
        usuario.setUser("maria");
        usuario.setCorreo("maria@gmail.com");

        TokensRecuperacionEntity tokenExpirado = new TokensRecuperacionEntity();
        tokenExpirado.setId(1);
        tokenExpirado.setIdUsuario(9);
        tokenExpirado.setCodigo("654321");
        tokenExpirado.setUsado(false);
        tokenExpirado.setFechaExpiracion(LocalDateTime.now().minusMinutes(1));

        when(usuariosRepository.findByUserOrCorreo("maria")).thenReturn(Optional.of(usuario));
        when(tokensRepository.findTopByIdUsuarioAndCodigoOrderByIdDesc(9, "654321"))
                .thenReturn(Optional.of(tokenExpirado));

        RecuperacionPasswordService service = new RecuperacionPasswordService(
                usuariosRepository, usuariosServices, tokensRepository, mailSenderProvider,
                "sistema@gmail.com", "app_pass");

        ApiException ex = assertThrows(ApiException.class,
                () -> service.restablecerPassword("maria", "654321", "nuevaClave1"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        assertTrue(tokenExpirado.getUsado());
    }

    @Test
    void restablecerPasswordExitosoActualizaClaveYMarcaUsado() {
        UsuariosEntity usuario = new UsuariosEntity();
        usuario.setId(9);
        usuario.setUser("maria");

        TokensRecuperacionEntity tokenValido = new TokensRecuperacionEntity();
        tokenValido.setId(2);
        tokenValido.setIdUsuario(9);
        tokenValido.setCodigo("112233");
        tokenValido.setUsado(false);
        tokenValido.setFechaExpiracion(LocalDateTime.now().plusMinutes(10));

        when(usuariosRepository.findByUserOrCorreo("maria")).thenReturn(Optional.of(usuario));
        when(tokensRepository.findTopByIdUsuarioAndCodigoOrderByIdDesc(9, "112233"))
                .thenReturn(Optional.of(tokenValido));

        RecuperacionPasswordService service = new RecuperacionPasswordService(
                usuariosRepository, usuariosServices, tokensRepository, mailSenderProvider,
                "sistema@gmail.com", "app_pass");

        service.restablecerPassword("maria", "112233", "nueva123");

        verify(usuariosServices).actualizarPassword(9, "nueva123");
        assertTrue(tokenValido.getUsado());
    }
}
