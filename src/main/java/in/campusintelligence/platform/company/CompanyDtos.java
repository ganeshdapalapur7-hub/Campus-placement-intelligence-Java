package in.campusintelligence.platform.company;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
public final class CompanyDtos {
    private CompanyDtos() {}
    public record Request(@NotBlank @Size(max=140) String name, @NotBlank @Size(max=90) String industry, @NotBlank @Size(max=100) String location, @Size(max=220) String website, @Size(max=500) String description) {}
    public record ApprovalRequest(@NotNull CompanyApprovalStatus status) {}
    public record View(Long id, String name, String industry, String location, String website, String description, CompanyApprovalStatus approvalStatus, LocalDateTime createdAt) {}
}
