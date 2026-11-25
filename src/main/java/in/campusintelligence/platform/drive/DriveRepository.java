package in.campusintelligence.platform.drive;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface DriveRepository extends JpaRepository<PlacementDrive,Long>{
 List<PlacementDrive> findAllByDeletedAtIsNull();
 List<PlacementDrive> findAllByCompany_IdAndDeletedAtIsNull(Long companyId);
}
