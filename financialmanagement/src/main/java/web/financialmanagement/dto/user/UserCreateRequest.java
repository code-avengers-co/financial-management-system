package web.financialmanagement.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import web.financialmanagement.core.validation.StrongPassword;
import web.financialmanagement.core.validation.UniqueValueAttribute;
import web.financialmanagement.core.validation.WellFormedEmail;
import web.financialmanagement.model.UserRole;
import web.financialmanagement.service.UniqueEmailService;

@UniqueValueAttribute(attribute = "email", service = UniqueEmailService.class,
        message = "Já existe um usuário cadastrado com este e-mail")
public record UserCreateRequest(
        @NotBlank(message = "O nome é obrigatório") String name,
        @NotBlank(message = "O e-mail é obrigatório") @WellFormedEmail String email,
        @NotBlank(message = "A senha é obrigatória") @StrongPassword String password,
        @NotNull(message = "O papel é obrigatório") UserRole role) {
}
