package in.campusintelligence.platform.application;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
public final class ApplicationDtos {
 private ApplicationDtos(){}
 public record Request(@NotNull Long driveId){}
 public record StatusRequest(@NotNull ApplicationStatus status,@Size(max=500) String note){}
 public record View(Long id,Long studentId,String student,String email,Long driveId,String drive,String company,String role,ApplicationStatus status,LocalDateTime appliedAt){}
 public record HistoryView(Long id,ApplicationStatus fromStatus,ApplicationStatus toStatus,String changedBy,String note,LocalDateTime changedAt){}
}
