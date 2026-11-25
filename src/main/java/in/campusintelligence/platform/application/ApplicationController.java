package in.campusintelligence.platform.application;
import in.campusintelligence.platform.security.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/applications")
public class ApplicationController {
 private final ApplicationService service; private final CurrentUserService current;
 public ApplicationController(ApplicationService service,CurrentUserService current){this.service=service;this.current=current;}
 @GetMapping public List<ApplicationDtos.View> list(){return service.listFor(current.get());}
 @PostMapping @PreAuthorize("hasRole('STUDENT')") @ResponseStatus(HttpStatus.CREATED) public ApplicationDtos.View create(@Valid @RequestBody ApplicationDtos.Request r){return service.createForStudent(r,current.get());}
 @PatchMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')") public ApplicationDtos.View updateStatus(@PathVariable Long id,@Valid @RequestBody ApplicationDtos.StatusRequest r){return service.updateStatus(id,r.status(),r.note(),current.get());}
 @GetMapping("/{id}/history") @PreAuthorize("hasRole('ADMIN')") public List<ApplicationDtos.HistoryView> history(@PathVariable Long id){return service.history(id);}
}
