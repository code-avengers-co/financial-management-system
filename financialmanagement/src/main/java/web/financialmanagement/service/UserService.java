package web.financialmanagement.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.financialmanagement.common.exception.EntidadeNaoEncontradaException;
import web.financialmanagement.dto.user.UserCreateRequest;
import web.financialmanagement.model.User;
import web.financialmanagement.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import web.financialmanagement.dto.user.UserResponse;
import web.financialmanagement.dto.user.UserSearchRequest;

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

    
    public Page<UserResponse> search(UserSearchRequest request, Pageable pageable) {
        String name = request.name() == null
                ? "" : request.name().trim();

        String email = request.email() == null
                ? "" : request.email().trim();

        return userRepository.search(name, email, request.role(), pageable)
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole(),
                        user.isActive()
                ));
    }

    @Transactional
    public boolean deactivate(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        User currentUser = findCurrentUser();

        // Impede que o administrador desative a própria conta
        if (user.getId().equals(currentUser.getId())) {
            return false;
        }

        user.setActive(false);
        userRepository.save(user);

        return true;
    }

    @Transactional
    public void activate(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        user.setActive(true);
        userRepository.save(user);
    }

}
