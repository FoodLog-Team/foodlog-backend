package team.foodlog.backend.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import team.foodlog.backend.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query(value = """
            SELECT u.timezone
            FROM User u
            WHERE u.id = :id
            """)
    Optional<String> findTimezoneById(Long id);

    @Query("SELECT u.email FROM User u WHERE u.id = :userId")
    Optional<String> getEmailById(Long userId);

}
