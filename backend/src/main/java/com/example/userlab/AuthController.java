package com.example.userlab;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    record LoginRequest(@NotBlank @Size(max = 50) String username,
                        @NotBlank @Size(max = 72) String password) {}

    private final AuthMapper mapper;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(AuthMapper mapper, PasswordEncoder encoder, JwtService jwt) {
        this.mapper = mapper;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody LoginRequest req) {
        AuthAccount account = mapper.find(req.username());
        if (account == null || !Boolean.TRUE.equals(account.enabled())
                || !encoder.matches(req.password(), account.passwordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return Map.of("token", jwt.issue(account.username()));
    }
}
