package in.campusintelligence.platform.company;
import in.campusintelligence.platform.security.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/companies")
public class CompanyController {
 private final CompanyService service; private final CurrentUserService current;
 public CompanyController(CompanyService service,CurrentUserService current){this.service=service;this.current=current;}
 @GetMapping public List<CompanyDtos.View> list(){return service.list(current.get());}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED) public CompanyDtos.View create(@Valid @RequestBody CompanyDtos.Request r){return service.create(r);}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public CompanyDtos.View update(@PathVariable Long id,@Valid @RequestBody CompanyDtos.Request r){return service.update(id,r);}
 @PatchMapping("/me") @PreAuthorize("hasRole('RECRUITER')") public CompanyDtos.View updateMine(@Valid @RequestBody CompanyDtos.Request r){return service.updateMine(r,current.get());}
 @PatchMapping("/{id}/approval") @PreAuthorize("hasRole('ADMIN')") public CompanyDtos.View updateApproval(@PathVariable Long id,@Valid @RequestBody CompanyDtos.ApprovalRequest r){return service.updateApproval(id,r.status());}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.softDelete(id);}
}
