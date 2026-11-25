package in.campusintelligence.platform.dashboard;
import in.campusintelligence.platform.security.CurrentUserService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
 private final DashboardService service;private final CurrentUserService current;
 public DashboardController(DashboardService service,CurrentUserService current){this.service=service;this.current=current;}
 @GetMapping("/summary") public Map<String,Object> summary(){return service.summary(current.get());}
}
