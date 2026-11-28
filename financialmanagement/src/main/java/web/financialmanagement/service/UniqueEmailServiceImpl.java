package web.financialmanagement.service;

import org.springframework.stereotype.Service;
import web.financialmanagement.dto.user.UserCreateRequest;
import web.financialmanagement.repository.UserRepository;

@Service
public class UniqueEmailServiceImpl implements UniqueEmailService {
    private final UserRepository userRepository;

    public UniqueEmailServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean isValueUnique(Object value, String attributeName, Object rootObject) {
        if (value == null) {
            return true;
        }

        if (rootObject instanceof UserCreateRequest) {
            return !userRepository.existsByEmailIgnoreCase((String) value);
        }

        throw new UnsupportedOperationException(
                "Validação de e-mail único não suportada para: " + rootObject.getClass().getName());
    }
}
