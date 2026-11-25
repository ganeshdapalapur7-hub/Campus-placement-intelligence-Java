package in.campusintelligence.platform.intelligence;
import in.campusintelligence.platform.security.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/intelligence")
public class IntelligenceController {
 private final IntelligenceService service;private final CurrentUserService current;
 public IntelligenceController(IntelligenceService service,CurrentUserService current){this.service=service;this.current=current;}
 @GetMapping("/overview") @PreAuthorize("hasRole('ADMIN')") public Map<String,Object> overview(){return service.overview();}
 @GetMapping("/recommendations/me") @PreAuthorize("hasRole('STUDENT')") public List<IntelligenceService.Recommendation> myRecommendations(){var student=current.get().getStudentProfile();if(student==null)throw new IllegalArgumentException("Student profile is not linked to this account.");return service.recommendations(student.getId());}
 @GetMapping("/recommendations/{studentId}") @PreAuthorize("hasRole('ADMIN')") public List<IntelligenceService.Recommendation> recommendations(@PathVariable Long studentId){return service.recommendations(studentId);}
}
