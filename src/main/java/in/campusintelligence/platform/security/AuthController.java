package in.campusintelligence.platform.security;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service; private final CurrentUserService current;
    public AuthController(AuthService service,CurrentUserService current){this.service=service;this.current=current;}
    @PostMapping("/login") public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest request){return service.login(request);}
    @GetMapping("/me") public AuthDtos.UserView me(){return service.view(current.get());}
}
