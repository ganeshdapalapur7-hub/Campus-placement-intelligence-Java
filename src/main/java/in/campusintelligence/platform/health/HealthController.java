package in.campusintelligence.platform.health;
import in.campusintelligence.platform.student.StudentRepository;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;import java.util.*;
@RestController @RequestMapping("/api/health")
public class HealthController {
 private final StudentRepository students; public HealthController(StudentRepository students){this.students=students;}
 @GetMapping public ResponseEntity<Map<String,Object>> health(){Map<String,Object> m=new LinkedHashMap<>();m.put("service","Campus Placement Intelligence API");m.put("timestamp",Instant.now().toString());try{students.count();m.put("status","UP");m.put("database","UP");m.put("databaseMode","H2 by default; PostgreSQL optional");return ResponseEntity.ok(m);}catch(Exception ex){m.put("status","DEGRADED");m.put("database","DOWN");m.put("message","Database health check failed. Inspect application logs.");return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(m);}}
}
