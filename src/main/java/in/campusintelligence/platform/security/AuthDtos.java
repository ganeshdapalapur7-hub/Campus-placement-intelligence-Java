package in.campusintelligence.platform.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class AuthDtos {
    private AuthDtos(){}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password){}
    public record UserView(Long id,String email,String fullName,Role role,Long studentId,Long companyId,LocalDateTime createdAt){}
    public record LoginResponse(String accessToken,String tokenType,long expiresInSeconds,UserView user){}
    public record RecruiterRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email String email,@NotBlank @Size(min=10,max=72) String password,@NotNull Long companyId){}
}
