package in.campusintelligence.platform.student;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
public final class StudentDtos {
    private StudentDtos(){}
    public record Request(@NotBlank @Size(max=120) String name,@NotBlank @Email @Size(max=160) String email,
        @NotBlank String branch,@NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,
        @NotNull @Min(2024) @Max(2040) Integer graduationYear,@NotNull List<@NotBlank String> skills,
        @Min(0) @Max(100) Integer resumeScore,Boolean verified,@Size(min=10,max=72) String initialPassword){}
    public record SelfProfileRequest(@NotBlank @Size(max=120) String name,
        @NotEmpty @Size(max=20) List<@NotBlank @Size(max=50) String> skills){}
    public record View(Long id,String name,String email,String branch,Double cgpa,Integer graduationYear,List<String> skills,Integer resumeScore,boolean verified,LocalDateTime createdAt){}
}
