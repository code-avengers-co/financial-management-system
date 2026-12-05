package web.financialmanagement.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import web.financialmanagement.model.User;
import web.financialmanagement.model.UserRole;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailAndActive(String email, boolean active);

    boolean existsByEmailIgnoreCase(String email);

        @Query("""
                SELECT u FROM User u
                WHERE (:name = '' OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%')))
                AND (:email = '' OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%')))
                AND (:role IS NULL OR u.role = :role)
                """)
        Page<User> search(
                @Param("name") String name,
                @Param("email") String email,
                @Param("role") UserRole role,
                Pageable pageable
        );

}
