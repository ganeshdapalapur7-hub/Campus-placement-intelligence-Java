package in.campusintelligence.platform.security;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlatformUserRepository extends JpaRepository<PlatformUser, Long> {
    Optional<PlatformUser> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);
    Optional<PlatformUser> findByStudentProfile_IdAndDeletedAtIsNull(Long studentId);
    List<PlatformUser> findAllByDeletedAtIsNullOrderByCreatedAtDesc();
    boolean existsByEmailIgnoreCaseAndDeletedAtIsNull(String email);
    boolean existsByEmailIgnoreCase(String email);
}
