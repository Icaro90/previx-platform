package com.example.icaro.demo.test.extinguisher.adapter.in.rest;

import com.example.icaro.demo.test.extinguisher.application.port.in.LoginUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final LoginUseCase login;

    public AuthController(LoginUseCase login) { this.login = login; }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginUseCase.LoginResult login(@Valid @RequestBody LoginRequest request) {
        return login.login(new LoginUseCase.LoginCommand(request.username(), request.password()));
    }

    public record LoginRequest(@NotBlank @Size(max = 120) String username,
                               @NotBlank @Size(max = 500) String password) {}
}
