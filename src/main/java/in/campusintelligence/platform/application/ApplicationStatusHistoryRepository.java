package in.campusintelligence.platform.application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory,Long>{List<ApplicationStatusHistory> findAllByApplication_IdOrderByChangedAtAsc(Long applicationId);}
