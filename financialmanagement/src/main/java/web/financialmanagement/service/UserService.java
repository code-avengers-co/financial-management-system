package web.financialmanagement.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.financialmanagement.common.exception.EntidadeNaoEncontradaException;
import web.financialmanagement.dto.user.UserCreateRequest;
import web.financialmanagement.model.User;
import web.financialmanagement.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findCurrentUser() {
        return userRepository.findByEmailAndActive(SecurityContextHolder.getContext().getAuthentication().getName(), true)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado"));
    }

    @Transactional
    public void save(UserCreateRequest request) {
        userRepository.save(toEntity(request));
    }

    private User toEntity(UserCreateRequest request) {
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setHashPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        user.setActive(true);

        return user;
    }
}
