package in.campusintelligence.platform.security;

import in.campusintelligence.platform.company.Company;
import in.campusintelligence.platform.student.Student;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "platform_users", uniqueConstraints = @UniqueConstraint(name = "uk_platform_user_email", columnNames = "email"))
public class PlatformUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 160) private String email;
    @Column(nullable = false, length = 120) private String fullName;
    @Column(nullable = false, length = 100) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private Role role;
    @Column(nullable = false) private boolean enabled = true;
    @Column(nullable = false) private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    @OneToOne(fetch = FetchType.EAGER) @JoinColumn(name = "student_id", unique = true)
    private Student studentProfile;
    @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "company_id")
    private Company companyProfile;

    protected PlatformUser() {}
    public PlatformUser(String email, String fullName, String passwordHash, Role role, Student studentProfile, Company companyProfile) {
        this.email = email.toLowerCase().trim(); this.fullName = fullName; this.passwordHash = passwordHash;
        this.role = role; this.studentProfile = studentProfile; this.companyProfile = companyProfile;
    }
    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public void softDelete() { this.deletedAt = LocalDateTime.now(); this.enabled = false; }
    public Long getId(){return id;} public String getEmail(){return email;} public String getFullName(){return fullName;}
    public String getPasswordHash(){return passwordHash;} public Role getRole(){return role;} public boolean isEnabled(){return enabled;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getDeletedAt(){return deletedAt;}
    public Student getStudentProfile(){return studentProfile;} public Company getCompanyProfile(){return companyProfile;}
    public void setEnabled(boolean enabled){this.enabled=enabled;} public void setDeletedAt(LocalDateTime deletedAt){this.deletedAt=deletedAt;}
    public void setEmail(String email){this.email=email.toLowerCase().trim();} public void setFullName(String fullName){this.fullName=fullName;}
}
