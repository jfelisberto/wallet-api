package br.com.jefweb.wallet.application.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.jefweb.wallet.application.dto.request.CreateUserRequest;
import br.com.jefweb.wallet.application.dto.response.UserResponse;
import br.com.jefweb.wallet.domain.model.User;
import br.com.jefweb.wallet.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Já existe uma conta registrada com este e-mail");
        }

        if (!request.password().equals(request.passwordConfirmation())) {
            throw new IllegalArgumentException("A senha e a confirmação de senha não coincidem");
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = User.builder()
            .name(request.name())
            .email(request.email())
            .password(passwordHash)
            .avatar(request.avatar())
            .admin(0)
            .active(1)
            .build();

        User saved = userRepository.save(user);
        return UserResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
            .stream()
            .map(UserResponse::fromEntity)
            .toList();
    }
}
