package in.campusintelligence.platform.drive;
import in.campusintelligence.platform.company.*;
import in.campusintelligence.platform.security.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;

@Service @Transactional
public class DriveService {
 private final DriveRepository repo; private final CompanyService companies;
 public DriveService(DriveRepository repo,CompanyService companies){this.repo=repo;this.companies=companies;}
 @Transactional(readOnly=true) public List<DriveDtos.View> list(PlatformUser actor){
   List<PlacementDrive> rows;
   if(actor.getRole()==Role.RECRUITER){
     if(actor.getCompanyProfile()==null||actor.getCompanyProfile().getDeletedAt()!=null)return List.of();
     rows=repo.findAllByCompany_IdAndDeletedAtIsNull(actor.getCompanyProfile().getId());
   } else {
     rows=repo.findAllByDeletedAtIsNull();
   }
   return rows.stream().filter(d->d.getCompany().getDeletedAt()==null)
           .filter(d->actor.getRole()==Role.ADMIN||d.getCompany().isApproved())
           .sorted(Comparator.comparing(PlacementDrive::getDeadline)).map(this::view).toList();
 }
 public DriveDtos.View create(DriveDtos.Request r,PlatformUser actor){
   Company c=companies.find(r.companyId());assertCompanyScope(actor,c);assertCompanyApproved(c);DriveStatus s=r.deadline().isBefore(LocalDate.now())?DriveStatus.CLOSED:DriveStatus.OPEN;
   return view(repo.save(new PlacementDrive(r.title(),c,r.role(),r.packageLpa(),r.minCgpa(),String.join(",",r.eligibleBranches()),String.join(",",r.requiredSkills()),r.deadline(),s,r.description())));
 }
 public DriveDtos.View update(Long id,DriveDtos.Request r,PlatformUser actor){PlacementDrive d=find(id);assertCompanyScope(actor,d.getCompany());Company c=companies.find(r.companyId());assertCompanyScope(actor,c);assertCompanyApproved(c);if(!d.getCompany().getId().equals(c.getId())&&actor.getRole()!=Role.ADMIN)throw new IllegalArgumentException("Recruiters can only manage drives for their linked company.");
   d.setTitle(r.title());d.setCompany(c);d.setRole(r.role());d.setPackageLpa(r.packageLpa());d.setMinCgpa(r.minCgpa());d.setEligibleBranchesCsv(String.join(",",r.eligibleBranches()));d.setRequiredSkillsCsv(String.join(",",r.requiredSkills()));d.setDeadline(r.deadline());d.setDescription(r.description());d.setStatus(r.deadline().isBefore(LocalDate.now())?DriveStatus.CLOSED:DriveStatus.OPEN);return view(repo.save(d));}
 public void softDelete(Long id){PlacementDrive d=find(id);d.softDelete();}
 public PlacementDrive find(Long id){return repo.findById(id).filter(d->d.getDeletedAt()==null&&d.getCompany().getDeletedAt()==null&&d.getCompany().isApproved()).orElseThrow(()->new EntityNotFoundException("Placement drive "+id+" was not found."));}
 private void assertCompanyScope(PlatformUser actor,Company c){if(actor.getRole()==Role.RECRUITER&&(actor.getCompanyProfile()==null||!actor.getCompanyProfile().getId().equals(c.getId())))throw new org.springframework.security.access.AccessDeniedException("Recruiters can manage drives only for their linked company.");}
 private void assertCompanyApproved(Company company){if(!company.isApproved())throw new IllegalArgumentException("The company must be approved before its placement drives can be published.");}
 public DriveDtos.View view(PlacementDrive d){return new DriveDtos.View(d.getId(),d.getTitle(),d.getCompany().getId(),d.getCompany().getName(),d.getCompany().getIndustry(),d.getRole(),d.getPackageLpa(),d.getMinCgpa(),split(d.getEligibleBranchesCsv()),split(d.getRequiredSkillsCsv()),d.getDeadline(),d.getStatus(),d.getDescription());}
 public static List<String> split(String csv){return csv==null||csv.isBlank()?List.of():Arrays.stream(csv.split(",")).map(String::trim).filter(s->!s.isBlank()).toList();}
}
