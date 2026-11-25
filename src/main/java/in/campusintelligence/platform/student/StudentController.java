package in.campusintelligence.platform.student;
import in.campusintelligence.platform.security.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/students")
public class StudentController {
    private final StudentService service; private final CurrentUserService current;
    public StudentController(StudentService service,CurrentUserService current){this.service=service;this.current=current;}
    @GetMapping @PreAuthorize("hasRole('ADMIN')") public List<StudentDtos.View> list(@RequestParam(required=false) String search){return service.list(search);}
    @GetMapping("/me") @PreAuthorize("hasRole('STUDENT')") public StudentDtos.View me(){return service.viewOwnProfile(current.get());}
    @PatchMapping("/me") @PreAuthorize("hasRole('STUDENT')") public StudentDtos.View updateMe(@Valid @RequestBody StudentDtos.SelfProfileRequest request){return service.updateOwnProfile(current.get(),request);}
    @GetMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public StudentDtos.View get(@PathVariable Long id){return service.get(id);}
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public StudentDtos.View create(@Valid @RequestBody StudentDtos.Request request){return service.create(request);}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public StudentDtos.View update(@PathVariable Long id,@Valid @RequestBody StudentDtos.Request request){return service.update(id,request);}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.softDelete(id);}
}
