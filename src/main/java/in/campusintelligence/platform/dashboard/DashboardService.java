package in.campusintelligence.platform.dashboard;
import in.campusintelligence.platform.student.StudentRepository;
import in.campusintelligence.platform.company.CompanyRepository;
import in.campusintelligence.platform.drive.*;
import in.campusintelligence.platform.application.*;
import in.campusintelligence.platform.security.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service public class DashboardService {
 private final StudentRepository students;private final CompanyRepository companies;private final DriveRepository drives;private final ApplicationRepository apps;
 public DashboardService(StudentRepository students,CompanyRepository companies,DriveRepository drives,ApplicationRepository apps){this.students=students;this.companies=companies;this.drives=drives;this.apps=apps;}
 @Transactional(readOnly=true) public Map<String,Object> summary(PlatformUser actor){
   List<PlacementDrive> visibleDrives;
   if(actor.getRole()==Role.RECRUITER){visibleDrives=actor.getCompanyProfile()==null||actor.getCompanyProfile().getDeletedAt()!=null?List.of():drives.findAllByCompany_IdAndDeletedAtIsNull(actor.getCompanyProfile().getId());}
   else visibleDrives=drives.findAllByDeletedAtIsNull();
   List<PlacementApplication> visibleApps=switch(actor.getRole()){case ADMIN->apps.findAll();case STUDENT->actor.getStudentProfile()==null?List.of():apps.findAllByStudent_IdOrderByAppliedAtDesc(actor.getStudentProfile().getId());case RECRUITER->actor.getCompanyProfile()==null||!actor.getCompanyProfile().isApproved()?List.of():apps.findAllByDrive_Company_IdOrderByAppliedAtDesc(actor.getCompanyProfile().getId());};
   long studentCount=actor.getRole()==Role.ADMIN?students.findAllByDeletedAtIsNull().size():actor.getRole()==Role.STUDENT?1:visibleApps.stream().map(a->a.getStudent().getId()).distinct().count();
   long companyCount=actor.getRole()==Role.RECRUITER?(actor.getCompanyProfile()==null||actor.getCompanyProfile().getDeletedAt()!=null?0:1):actor.getRole()==Role.STUDENT?companies.findAllByDeletedAtIsNull().stream().filter(c->c.isApproved()).count():companies.findAllByDeletedAtIsNull().size();
   long active=visibleDrives.stream().filter(d->d.getCompany().isApproved()&&(d.getStatus()==DriveStatus.OPEN||d.getStatus()==DriveStatus.UPCOMING)).count();
   Map<String,Long> f=new LinkedHashMap<>();for(ApplicationStatus st:ApplicationStatus.values())f.put(label(st),visibleApps.stream().filter(a->a.getStatus()==st).count());
   long offers=f.getOrDefault("Offered",0L);Map<String,Object> out=new LinkedHashMap<>();out.put("totalStudents",studentCount);out.put("totalCompanies",companyCount);out.put("activeDrives",active);out.put("totalApplications",visibleApps.size());out.put("offers",offers);out.put("placementRate",studentCount==0?0:Math.round(offers*1000.0/studentCount)/10.0);out.put("applicationFunnel",f);out.put("role",actor.getRole().name());return out;
 }
 private String label(ApplicationStatus s){return switch(s){case APPLIED->"Applied";case SHORTLISTED->"Shortlisted";case INTERVIEW->"Interview";case OFFERED->"Offered";case REJECTED->"Rejected";};}
}
