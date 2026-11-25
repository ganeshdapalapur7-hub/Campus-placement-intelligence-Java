package in.campusintelligence.platform.security;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PlatformUserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(PlatformUserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    public AuthDtos.LoginResponse login(AuthDtos.LoginRequest request){
        PlatformUser user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(request.email()).orElseThrow(()->new BadCredentialsException("Invalid email or password."));
        if(!user.isEnabled() || !encoder.matches(request.password(),user.getPasswordHash())) throw new BadCredentialsException("Invalid email or password.");
        return new AuthDtos.LoginResponse(jwt.issue(user),"Bearer",jwt.getTtlSeconds(),view(user));
    }
    public AuthDtos.UserView view(PlatformUser u){return new AuthDtos.UserView(u.getId(),u.getEmail(),u.getFullName(),u.getRole(),u.getStudentProfile()==null?null:u.getStudentProfile().getId(),u.getCompanyProfile()==null?null:u.getCompanyProfile().getId(),u.getCreatedAt());}
}
