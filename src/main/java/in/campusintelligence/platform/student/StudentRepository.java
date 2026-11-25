package in.campusintelligence.platform.student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentRepository extends JpaRepository<Student,Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Student> findByEmailIgnoreCase(String email);
    List<Student> findAllByDeletedAtIsNull();
    Optional<Student> findByIdAndDeletedAtIsNull(Long id);
}
