package br.com.jefweb.wallet.application.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jefweb.wallet.application.dto.request.LoginRequest;
import br.com.jefweb.wallet.application.dto.response.LoginResponse;
import br.com.jefweb.wallet.domain.model.User;
import br.com.jefweb.wallet.domain.repository.UserRepository;
import br.com.jefweb.wallet.infrastructure.security.JwtService;
import br.com.jefweb.wallet.infrastructure.security.TokenBlacklistService;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (user.getActive() != null && user.getActive() == 0) {
            throw new BadCredentialsException("Usuário inativo");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = jwtService.generateToken(user.getId(), user.getEmail());

        return new LoginResponse(
            token,
            "Bearer",
            jwtService.getExpirationSeconds(),
            user.getId(),
            user.getEmail()
        );
    }

    private Claims extractClaimsFromBearer(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Token Bearer ausente");
        }
        return jwtService.parseAndValidate(authorizationHeader.substring(7).trim());
    }

    @Transactional
    public void logout(String authorizationHeader) {
        Claims claims = extractClaimsFromBearer(authorizationHeader);
        tokenBlacklistService.revokeToken(claims);
    }

    @Transactional(readOnly = true)
    public void logoutAll(String authorizationHeader) {
        Claims claims = extractClaimsFromBearer(authorizationHeader);
        String uidClaim = claims.get("uid", String.class);
        if (uidClaim == null) {
            throw new IllegalArgumentException("Token inválido");
        }

        Duration remaining = claims.getExpiration() != null
            ? Duration.between(Instant.now(), claims.getExpiration().toInstant())
            : Duration.ofSeconds(jwtService.getExpirationSeconds());

        if (remaining.isPositive()) {
            tokenBlacklistService.revokeAllForUser(UUID.fromString(uidClaim), remaining);
        }
        tokenBlacklistService.revokeToken(claims);
    }
}
