package in.campusintelligence.platform.application;

import in.campusintelligence.platform.student.Student;
import in.campusintelligence.platform.drive.PlacementDrive;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="placement_applications", uniqueConstraints=@UniqueConstraint(name="uk_student_drive",columnNames={"student_id","drive_id"}))
public class PlacementApplication {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="student_id") private Student student;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="drive_id") private PlacementDrive drive;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ApplicationStatus status;
    @Column(nullable=false) private LocalDateTime appliedAt;
    protected PlacementApplication(){}
    public PlacementApplication(Student student,PlacementDrive drive){this.student=student;this.drive=drive;this.status=ApplicationStatus.APPLIED;this.appliedAt=LocalDateTime.now();}
    public Long getId(){return id;} public Student getStudent(){return student;} public PlacementDrive getDrive(){return drive;} public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus s){status=s;} public LocalDateTime getAppliedAt(){return appliedAt;}
}
