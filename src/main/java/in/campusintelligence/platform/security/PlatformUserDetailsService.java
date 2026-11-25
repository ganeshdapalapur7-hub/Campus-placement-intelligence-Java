package in.campusintelligence.platform.security;

import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class PlatformUserDetailsService implements UserDetailsService {
    private final PlatformUserRepository users;
    public PlatformUserDetailsService(PlatformUserRepository users){this.users=users;}
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        PlatformUser user = users.findByEmailIgnoreCaseAndDeletedAtIsNull(username)
                .orElseThrow(() -> new UsernameNotFoundException("Account not found."));
        return User.withUsername(user.getEmail()).password(user.getPasswordHash())
                .authorities("ROLE_" + user.getRole().name()).disabled(!user.isEnabled()).build();
    }
}
