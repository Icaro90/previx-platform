package com.previx.platform.extinguisher.adapter.in.rest;

import com.previx.platform.extinguisher.application.auth.InvalidCredentialsException;
import com.previx.platform.extinguisher.application.auth.InvalidInvitationException;
import com.previx.platform.extinguisher.application.auth.InvitationConflictException;
import com.previx.platform.extinguisher.application.auth.InvalidAccountAccessRequestException;
import com.previx.platform.extinguisher.application.auth.InvalidAccountAccessTokenException;
import com.previx.platform.extinguisher.application.auth.UsernameConflictException;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthExceptionHandler {
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, String>> invalidCredentials() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Usuário ou senha inválidos."));
    }

    @ExceptionHandler(InvalidInvitationException.class)
    public ResponseEntity<Map<String, String>> invalidInvitation() {
        return ResponseEntity.badRequest().body(Map.of("message", "Convite inválido ou expirado."));
    }

    @ExceptionHandler(InvitationConflictException.class)
    public ResponseEntity<Map<String, String>> invitationConflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Usuário já cadastrado ou com convite ativo."));
    }

    @ExceptionHandler(UsernameConflictException.class)
    public ResponseEntity<Map<String, String>> usernameConflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Este nome de usuário já está em uso."));
    }

    @ExceptionHandler(InvalidAccountAccessTokenException.class)
    public ResponseEntity<Map<String, String>> invalidAccountAccessToken() {
        return ResponseEntity.badRequest().body(Map.of("message", "Link inválido, expirado ou já utilizado."));
    }

    @ExceptionHandler(InvalidAccountAccessRequestException.class)
    public ResponseEntity<Map<String, String>> invalidAccountAccessRequest() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Solicitação não encontrada ou não disponível."));
    }
}
