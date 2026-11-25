package in.campusintelligence.platform.security;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final PlatformUserRepository users;
    public CurrentUserService(PlatformUserRepository users){this.users=users;}
    public PlatformUser get(){
        var auth=SecurityContextHolder.getContext().getAuthentication();
        if(auth==null || !auth.isAuthenticated()) throw new IllegalStateException("Authentication is required.");
        return users.findByEmailIgnoreCaseAndDeletedAtIsNull(auth.getName()).orElseThrow(()->new EntityNotFoundException("Account not found."));
    }
}
