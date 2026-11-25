package in.campusintelligence.platform.application;

import in.campusintelligence.platform.security.*;
import in.campusintelligence.platform.student.Student;
import in.campusintelligence.platform.drive.PlacementDrive;
import in.campusintelligence.platform.drive.DriveService;
import in.campusintelligence.platform.drive.DriveStatus;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service @Transactional
public class ApplicationService {
 private final ApplicationRepository repo; private final DriveService drives; private final ApplicationStatusHistoryRepository history;
 public ApplicationService(ApplicationRepository repo,DriveService drives,ApplicationStatusHistoryRepository history){this.repo=repo;this.drives=drives;this.history=history;}
 @Transactional(readOnly=true) public List<ApplicationDtos.View> listFor(PlatformUser actor){
   List<PlacementApplication> rows=switch(actor.getRole()){
     case ADMIN -> repo.findAll().stream().sorted(Comparator.comparing(PlacementApplication::getAppliedAt).reversed()).toList();
     case STUDENT -> {if(actor.getStudentProfile()==null)yield List.of();yield repo.findAllByStudent_IdOrderByAppliedAtDesc(actor.getStudentProfile().getId());}
     case RECRUITER -> {if(actor.getCompanyProfile()==null||!actor.getCompanyProfile().isApproved())yield List.of();yield repo.findAllByDrive_Company_IdOrderByAppliedAtDesc(actor.getCompanyProfile().getId());}
   };
   boolean includeStudentEmail=actor.getRole()!=Role.RECRUITER;
   return rows.stream().map(application->view(application,includeStudentEmail)).toList();
 }
 public ApplicationDtos.View createForStudent(ApplicationDtos.Request r,PlatformUser actor){
   Student s=actor.getStudentProfile();if(s==null||s.getDeletedAt()!=null)throw new IllegalArgumentException("The signed-in student account is not linked to an active student profile.");
   PlacementDrive d=drives.find(r.driveId());
   if(repo.existsByStudent_IdAndDrive_Id(s.getId(),d.getId()))throw new IllegalArgumentException("You have already applied to this drive.");
   if(d.getDeadline().isBefore(LocalDate.now()))throw new IllegalArgumentException("The application deadline for this drive has passed.");
   if(d.getStatus()!=DriveStatus.OPEN)throw new IllegalArgumentException("Applications are not open for this drive.");
   if(s.getCgpa()<d.getMinCgpa())throw new IllegalArgumentException("Your CGPA is below the drive eligibility requirement.");
   if(!DriveService.split(d.getEligibleBranchesCsv()).stream().anyMatch(b->b.equalsIgnoreCase(s.getBranch())))throw new IllegalArgumentException("Your branch is not eligible for this drive.");
   return view(repo.save(new PlacementApplication(s,d)));
 }
 public ApplicationDtos.View updateStatus(Long id,ApplicationStatus status,String note,PlatformUser actor){
   PlacementApplication a=repo.findById(id).orElseThrow(()->new EntityNotFoundException("Application "+id+" was not found."));
   ApplicationStatus previous=a.getStatus(); if(previous==status)return view(a);
   if(previous==ApplicationStatus.REJECTED||previous==ApplicationStatus.OFFERED)throw new IllegalArgumentException("A closed application stage cannot be changed.");
   boolean valid=switch(previous){case APPLIED->status==ApplicationStatus.SHORTLISTED||status==ApplicationStatus.REJECTED;case SHORTLISTED->status==ApplicationStatus.INTERVIEW||status==ApplicationStatus.REJECTED;case INTERVIEW->status==ApplicationStatus.OFFERED||status==ApplicationStatus.REJECTED;default->false;};
   if(!valid)throw new IllegalArgumentException("Invalid stage transition from "+previous+" to "+status+".");
   a.setStatus(status);repo.save(a);history.save(new ApplicationStatusHistory(a,previous,status,actor.getEmail(),note));return view(a);
 }
 @Transactional(readOnly=true) public List<ApplicationDtos.HistoryView> history(Long id){
   if(!repo.existsById(id))throw new EntityNotFoundException("Application "+id+" was not found.");
   return history.findAllByApplication_IdOrderByChangedAtAsc(id).stream().map(h->new ApplicationDtos.HistoryView(h.getId(),h.getFromStatus(),h.getToStatus(),h.getChangedBy(),h.getNote(),h.getChangedAt())).toList();
 }
 public ApplicationDtos.View view(PlacementApplication a){return view(a,true);}
 private ApplicationDtos.View view(PlacementApplication a,boolean includeStudentEmail){return new ApplicationDtos.View(a.getId(),a.getStudent().getId(),a.getStudent().getName(),includeStudentEmail?a.getStudent().getEmail():null,a.getDrive().getId(),a.getDrive().getTitle(),a.getDrive().getCompany().getName(),a.getDrive().getRole(),a.getStatus(),a.getAppliedAt());}
}
