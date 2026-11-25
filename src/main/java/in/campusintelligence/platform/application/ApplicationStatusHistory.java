package in.campusintelligence.platform.application;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="application_status_history")
public class ApplicationStatusHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="application_id") private PlacementApplication application;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ApplicationStatus fromStatus;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ApplicationStatus toStatus;
 @Column(nullable=false,length=160) private String changedBy;
 @Column(length=500) private String note;
 @Column(nullable=false) private LocalDateTime changedAt;
 protected ApplicationStatusHistory(){}
 public ApplicationStatusHistory(PlacementApplication application,ApplicationStatus from,ApplicationStatus to,String changedBy,String note){this.application=application;this.fromStatus=from;this.toStatus=to;this.changedBy=changedBy;this.note=note;this.changedAt=LocalDateTime.now();}
 public Long getId(){return id;} public ApplicationStatus getFromStatus(){return fromStatus;} public ApplicationStatus getToStatus(){return toStatus;} public String getChangedBy(){return changedBy;} public String getNote(){return note;} public LocalDateTime getChangedAt(){return changedAt;}
}
