package in.campusintelligence.platform.drive;

import in.campusintelligence.platform.company.Company;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name="placement_drives")
public class PlacementDrive {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=160) private String title;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="company_id") private Company company;
    @Column(nullable=false,length=100) private String role;
    @Column(nullable=false,precision=8,scale=2) private BigDecimal packageLpa;
    @Column(nullable=false) private Double minCgpa;
    @Column(length=300) private String eligibleBranchesCsv;
    @Column(length=1000) private String requiredSkillsCsv;
    @Column(nullable=false) private LocalDate deadline;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private DriveStatus status;
    @Column(length=700) private String description;
    private LocalDateTime deletedAt;
    protected PlacementDrive(){}
    public PlacementDrive(String title,Company company,String role,BigDecimal packageLpa,Double minCgpa,String eligibleBranchesCsv,String requiredSkillsCsv,LocalDate deadline,DriveStatus status,String description){this.title=title;this.company=company;this.role=role;this.packageLpa=packageLpa;this.minCgpa=minCgpa;this.eligibleBranchesCsv=eligibleBranchesCsv;this.requiredSkillsCsv=requiredSkillsCsv;this.deadline=deadline;this.status=status;this.description=description;}
    public void softDelete(){this.deletedAt=LocalDateTime.now();}
    public LocalDateTime getDeletedAt(){return deletedAt;}
    public Long getId(){return id;} public String getTitle(){return title;} public Company getCompany(){return company;} public String getRole(){return role;}
    public BigDecimal getPackageLpa(){return packageLpa;} public Double getMinCgpa(){return minCgpa;} public String getEligibleBranchesCsv(){return eligibleBranchesCsv;}
    public String getRequiredSkillsCsv(){return requiredSkillsCsv;} public LocalDate getDeadline(){return deadline;} public DriveStatus getStatus(){return status;} public void setStatus(DriveStatus s){status=s;} public String getDescription(){return description;} public void setTitle(String v){title=v;} public void setCompany(Company v){company=v;} public void setRole(String v){role=v;} public void setPackageLpa(BigDecimal v){packageLpa=v;} public void setMinCgpa(Double v){minCgpa=v;} public void setEligibleBranchesCsv(String v){eligibleBranchesCsv=v;} public void setRequiredSkillsCsv(String v){requiredSkillsCsv=v;} public void setDeadline(LocalDate v){deadline=v;} public void setDescription(String v){description=v;}
}
