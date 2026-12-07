package web.financialmanagement.dto.user;

import web.financialmanagement.model.UserRole;

public record UserSearchRequest (
    String name, 
    String email, 
    UserRole role
){
    public boolean isEmpty(){
        return (name == null || name.isBlank())
        && (email ==  null || email.isBlank())
        && role == null;
    }
}
