package in.campusintelligence.platform.company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CompanyRepository extends JpaRepository<Company,Long>{
 boolean existsByNameIgnoreCase(String name);
 Optional<Company> findByIdAndDeletedAtIsNull(Long id);
 List<Company> findAllByDeletedAtIsNull();
}
