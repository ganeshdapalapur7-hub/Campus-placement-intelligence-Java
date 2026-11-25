package in.campusintelligence.platform.company;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name = "companies")
public class Company {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 140) private String name;
    @Column(nullable = false, length = 90) private String industry;
    @Column(nullable = false, length = 100) private String location;
    @Column(length = 220) private String website;
    @Column(length = 500) private String description;
    @Enumerated(EnumType.STRING) @Column(name = "approval_status", length = 20) private CompanyApprovalStatus approvalStatus;
    @Column(nullable = false) private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    protected Company() {}
    public Company(String name, String industry, String location, String website, String description) { this.name=name; this.industry=industry; this.location=location; this.website=website; this.description=description; }
    @PrePersist void onCreate(){ if(createdAt==null) createdAt=LocalDateTime.now(); }
    public void softDelete(){this.deletedAt=LocalDateTime.now();}
    public LocalDateTime getDeletedAt(){return deletedAt;}
    public CompanyApprovalStatus getApprovalStatus(){return approvalStatus==null?CompanyApprovalStatus.APPROVED:approvalStatus;}
    public boolean isApproved(){return getApprovalStatus()==CompanyApprovalStatus.APPROVED;}
    public void setApprovalStatus(CompanyApprovalStatus approvalStatus){this.approvalStatus=approvalStatus;}
    public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getIndustry(){return industry;} public void setIndustry(String v){industry=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public String getWebsite(){return website;} public void setWebsite(String v){website=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
