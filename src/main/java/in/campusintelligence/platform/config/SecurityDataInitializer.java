package in.campusintelligence.platform.config;

import in.campusintelligence.platform.security.*;
import in.campusintelligence.platform.student.StudentRepository;
import in.campusintelligence.platform.company.CompanyRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityDataInitializer {
 @Bean
 @Order(2)
 CommandLineRunner seedRoleAccounts(
         PlatformUserRepository users,
         StudentRepository students,
         CompanyRepository companies,
         PasswordEncoder encoder,
         @Value("${app.security.seed-demo-users:false}") boolean enabled,
         @Value("${app.security.demo-admin-email:}") String adminEmail,
         @Value("${app.security.demo-admin-password:}") String adminPassword,
         @Value("${app.security.demo-recruiter-email:}") String recruiterEmail,
         @Value("${app.security.demo-recruiter-password:}") String recruiterPassword,
         @Value("${app.security.demo-student-password:}") String studentPassword) {
  return args -> {
   if (!enabled) return;

   String configuredAdminEmail = required("APP_DEMO_ADMIN_EMAIL", adminEmail);
   String configuredAdminPassword = required("APP_DEMO_ADMIN_PASSWORD", adminPassword);
   String configuredRecruiterEmail = required("APP_DEMO_RECRUITER_EMAIL", recruiterEmail);
   String configuredRecruiterPassword = required("APP_DEMO_RECRUITER_PASSWORD", recruiterPassword);
   String configuredStudentPassword = required("APP_DEMO_STUDENT_PASSWORD", studentPassword);

   if (!users.existsByEmailIgnoreCase(configuredAdminEmail)) {
    users.save(new PlatformUser(configuredAdminEmail, "Campus Administrator", encoder.encode(configuredAdminPassword), Role.ADMIN, null, null));
   }

   var company = companies.findAllByDeletedAtIsNull().stream()
           .filter(c -> c.getName().equalsIgnoreCase("Vertex Labs"))
           .findFirst()
           .orElse(null);
   if (company != null && !users.existsByEmailIgnoreCase(configuredRecruiterEmail)) {
    users.save(new PlatformUser(configuredRecruiterEmail, "Vertex Labs Recruiter", encoder.encode(configuredRecruiterPassword), Role.RECRUITER, null, company));
   }

   for (var student : students.findAllByDeletedAtIsNull()) {
    if (!users.existsByEmailIgnoreCase(student.getEmail())) {
     users.save(new PlatformUser(student.getEmail(), student.getName(), encoder.encode(configuredStudentPassword), Role.STUDENT, student, null));
    }
   }
  };
 }

 private static String required(String environmentVariable, String value) {
  if (value == null || value.isBlank()) {
   throw new IllegalStateException("Demo account seeding is enabled, but " + environmentVariable + " is not configured.");
  }
  return value.trim();
 }
}
