package in.campusintelligence.platform.security;

import in.campusintelligence.platform.company.CompanyRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/admin/users") @PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final PlatformUserRepository users; private final CompanyRepository companies; private final PasswordEncoder encoder; private final AuthService auth;
    public AdminUserController(PlatformUserRepository users,CompanyRepository companies,PasswordEncoder encoder,AuthService auth){this.users=users;this.companies=companies;this.encoder=encoder;this.auth=auth;}
    @GetMapping public List<AuthDtos.UserView> list(){return users.findAllByDeletedAtIsNullOrderByCreatedAtDesc().stream().map(auth::view).toList();}
    @PostMapping("/recruiters") @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.UserView createRecruiter(@Valid @RequestBody AuthDtos.RecruiterRequest r){
        if(users.existsByEmailIgnoreCase(r.email())) throw new IllegalArgumentException("An account with this email already exists.");
        var company=companies.findByIdAndDeletedAtIsNull(r.companyId()).orElseThrow(()->new EntityNotFoundException("Company not found."));
        PlatformUser u=users.save(new PlatformUser(r.email(),r.fullName().trim(),encoder.encode(r.password()),Role.RECRUITER,null,company));
        return auth.view(u);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void softDelete(@PathVariable Long id){PlatformUser u=users.findById(id).orElseThrow(()->new EntityNotFoundException("Account not found."));if(u.getRole()==Role.ADMIN)throw new IllegalArgumentException("Admin accounts cannot be deleted from this screen.");u.softDelete();users.save(u);}
}
