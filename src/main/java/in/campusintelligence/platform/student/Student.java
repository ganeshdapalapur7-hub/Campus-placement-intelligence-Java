package in.campusintelligence.platform.student;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "students", uniqueConstraints = @UniqueConstraint(name = "uk_student_email", columnNames = "email"))
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 160)
    private String email;
    @Column(nullable = false, length = 40)
    private String branch;
    @Column(nullable = false)
    private Double cgpa;
    @Column(nullable = false)
    private Integer graduationYear;
    @Column(length = 1200)
    private String skillsCsv;
    @Column(nullable = false)
    private Integer resumeScore = 60;
    @Column(nullable = false)
    private boolean verified;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    protected Student() {}

    public Student(String name, String email, String branch, Double cgpa, Integer graduationYear,
                   String skillsCsv, Integer resumeScore, boolean verified) {
        this.name = name; this.email = email; this.branch = branch; this.cgpa = cgpa;
        this.graduationYear = graduationYear; this.skillsCsv = skillsCsv;
        this.resumeScore = resumeScore == null ? 60 : resumeScore; this.verified = verified;
    }

    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public void softDelete() { this.deletedAt = LocalDateTime.now(); }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public Double getCgpa() { return cgpa; }
    public void setCgpa(Double cgpa) { this.cgpa = cgpa; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public String getSkillsCsv() { return skillsCsv; }
    public void setSkillsCsv(String skillsCsv) { this.skillsCsv = skillsCsv; }
    public Integer getResumeScore() { return resumeScore; }
    public void setResumeScore(Integer resumeScore) { this.resumeScore = resumeScore; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
