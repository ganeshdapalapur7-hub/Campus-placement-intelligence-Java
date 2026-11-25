package in.campusintelligence.platform.drive;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public final class DriveDtos {
    private DriveDtos(){}
    public record Request(@NotBlank String title,@NotNull Long companyId,@NotBlank String role,@NotNull @DecimalMin("0.1") BigDecimal packageLpa,@NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double minCgpa,@NotEmpty List<@NotBlank String> eligibleBranches,@NotEmpty List<@NotBlank String> requiredSkills,@NotNull @FutureOrPresent LocalDate deadline,String description){}
    public record View(Long id,String title,Long companyId,String company,String industry,String role,BigDecimal packageLpa,Double minCgpa,List<String> eligibleBranches,List<String> requiredSkills,LocalDate deadline,DriveStatus status,String description){}
}
