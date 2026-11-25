package in.campusintelligence.platform.company;
import in.campusintelligence.platform.security.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class CompanyService {
 private final CompanyRepository repo; private final PlatformUserRepository users;
 public CompanyService(CompanyRepository repo,PlatformUserRepository users){this.repo=repo;this.users=users;}
 @Transactional(readOnly=true) public List<CompanyDtos.View> list(PlatformUser actor){
   if(actor.getRole()==Role.RECRUITER){if(actor.getCompanyProfile()==null||actor.getCompanyProfile().getDeletedAt()!=null)return List.of();return List.of(view(find(actor.getCompanyProfile().getId())));}
   return repo.findAllByDeletedAtIsNull().stream()
           .filter(company->actor.getRole()!=Role.STUDENT||company.isApproved())
           .map(this::view).toList();
 }
 public CompanyDtos.View create(CompanyDtos.Request r){if(repo.existsByNameIgnoreCase(r.name()))throw new IllegalArgumentException("Company already exists.");Company company=new Company(r.name().trim(),r.industry().trim(),r.location().trim(),r.website(),r.description());company.setApprovalStatus(CompanyApprovalStatus.PENDING);return view(repo.save(company));}
 public CompanyDtos.View update(Long id,CompanyDtos.Request r){Company c=find(id);c.setName(r.name().trim());c.setIndustry(r.industry().trim());c.setLocation(r.location().trim());c.setWebsite(r.website());c.setDescription(r.description());return view(repo.save(c));}
 public CompanyDtos.View updateMine(CompanyDtos.Request r,PlatformUser actor){
   if(actor.getCompanyProfile()==null||actor.getCompanyProfile().getDeletedAt()!=null)throw new EntityNotFoundException("The signed-in recruiter is not linked to an active company.");
   Company c=find(actor.getCompanyProfile().getId());
   c.setName(r.name().trim());c.setIndustry(r.industry().trim());c.setLocation(r.location().trim());c.setWebsite(r.website());c.setDescription(r.description());
   return view(repo.save(c));
 }
 public CompanyDtos.View updateApproval(Long id,CompanyApprovalStatus status){Company company=find(id);company.setApprovalStatus(status);return view(repo.save(company));}
 public void softDelete(Long id){Company c=find(id);c.softDelete();users.findAllByDeletedAtIsNullOrderByCreatedAtDesc().stream().filter(u->u.getCompanyProfile()!=null&&u.getCompanyProfile().getId().equals(id)).forEach(PlatformUser::softDelete);}
 public Company find(Long id){return repo.findByIdAndDeletedAtIsNull(id).orElseThrow(()->new EntityNotFoundException("Company "+id+" was not found."));}
 public CompanyDtos.View view(Company c){return new CompanyDtos.View(c.getId(),c.getName(),c.getIndustry(),c.getLocation(),c.getWebsite(),c.getDescription(),c.getApprovalStatus(),c.getCreatedAt());}
}
