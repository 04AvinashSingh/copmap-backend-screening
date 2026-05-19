package in.copmap.backend.identity;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByBadgeNumber(String badgeNumber);
}
