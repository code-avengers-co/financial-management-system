package web.financialmanagement.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import web.financialmanagement.common.exception.EntidadeNaoEncontradaException;
import web.financialmanagement.model.User;
import web.financialmanagement.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User findCurrentUser() {
        return userRepository.findByEmailAndActive(SecurityContextHolder.getContext().getAuthentication().getName(), true)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Usuário não encontrado"));
    }
}
