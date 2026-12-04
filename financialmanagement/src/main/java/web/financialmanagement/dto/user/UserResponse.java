package web.financialmanagement.dto.user;

import web.financialmanagement.model.UserRole;

public record UserResponse(
    Long id,
    String name,
    String email,
    UserRole role,
    boolean active
) 
{

} 
