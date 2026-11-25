package in.campusintelligence.platform.drive;
import in.campusintelligence.platform.security.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/drives")
public class DriveController {
 private final DriveService service; private final CurrentUserService current;
 public DriveController(DriveService service,CurrentUserService current){this.service=service;this.current=current;}
 @GetMapping public List<DriveDtos.View> list(){return service.list(current.get());}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')") @ResponseStatus(HttpStatus.CREATED) public DriveDtos.View create(@Valid @RequestBody DriveDtos.Request r){return service.create(r,current.get());}
 @PutMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')") public DriveDtos.View update(@PathVariable Long id,@Valid @RequestBody DriveDtos.Request r){return service.update(id,r,current.get());}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.softDelete(id);}
}
