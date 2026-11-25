package in.campusintelligence.platform.application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApplicationRepository extends JpaRepository<PlacementApplication,Long>{
 boolean existsByStudent_IdAndDrive_Id(Long studentId,Long driveId); boolean existsByStudent_Id(Long studentId);
 long countByStatus(ApplicationStatus status);
 List<PlacementApplication> findAllByStudent_IdOrderByAppliedAtDesc(Long studentId);
 List<PlacementApplication> findAllByDrive_Company_IdOrderByAppliedAtDesc(Long companyId);
}
