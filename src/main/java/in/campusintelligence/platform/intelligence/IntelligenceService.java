package in.campusintelligence.platform.intelligence;

import in.campusintelligence.platform.student.*;
import in.campusintelligence.platform.drive.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service public class IntelligenceService {
    private final StudentService students; private final StudentRepository studentRepo; private final DriveRepository drives; private final DriveService driveService;
    public IntelligenceService(StudentService students,StudentRepository studentRepo,DriveRepository drives,DriveService driveService){this.students=students;this.studentRepo=studentRepo;this.drives=drives;this.driveService=driveService;}

    public record Recommendation(Long driveId,String drive,String company,String role,double packageLpa,int matchScore,List<String> matchedSkills,List<String> missingSkills,String eligibility,String deadline){}

    @Transactional(readOnly=true)
    public List<Recommendation> recommendations(Long studentId){
        Student s=students.find(studentId); Set<String> studentSkills=split(s.getSkillsCsv()).stream().map(IntelligenceService::norm).collect(Collectors.toSet());
        return drives.findAllByDeletedAtIsNull().stream().filter(d->d.getCompany().getDeletedAt()==null&&d.getCompany().isApproved()).filter(d->d.getStatus()==DriveStatus.OPEN||d.getStatus()==DriveStatus.UPCOMING)
                .map(d->{List<String> required=driveService.view(d).requiredSkills();List<String> matched=required.stream().filter(x->studentSkills.contains(norm(x))).toList();List<String> missing=required.stream().filter(x->!studentSkills.contains(norm(x))).toList();
                    double skills=required.isEmpty()?100:matched.size()*100.0/required.size();double academic=d.getMinCgpa()<=0?100:Math.min(100,s.getCgpa()/d.getMinCgpa()*100);boolean branch=driveService.view(d).eligibleBranches().stream().anyMatch(b->b.equalsIgnoreCase(s.getBranch()));int score=branch?(int)Math.round(skills*.65+academic*.25+10):0;
                    String eligibility=!branch?"Branch not eligible":s.getCgpa()<d.getMinCgpa()?"CGPA below cutoff":"Eligible";
                    return new Recommendation(d.getId(),d.getTitle(),d.getCompany().getName(),d.getRole(),d.getPackageLpa().doubleValue(),Math.min(100,score),matched,missing,eligibility,d.getDeadline().toString());})
                .sorted(Comparator.comparingInt(Recommendation::matchScore).reversed()).toList();
    }

    @Transactional(readOnly=true)
    public Map<String,Object> overview(){
        Map<String,Long> demand=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(PlacementDrive d:drives.findAllByDeletedAtIsNull()) if(d.getCompany().getDeletedAt()==null&&d.getCompany().isApproved()) for(String skill:split(d.getRequiredSkillsCsv())) demand.merge(skill,1L,Long::sum);
        List<Map<String,Object>> top=demand.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed()).limit(8).map(e->{Map<String,Object> row=new LinkedHashMap<>();row.put("skill",e.getKey());row.put("demand",e.getValue());return row;}).toList();
        double average=studentRepo.findAllByDeletedAtIsNull().stream().mapToInt(s->s.getResumeScore()==null?0:s.getResumeScore()).average().orElse(0);
        Map<String,Object> out=new LinkedHashMap<>();out.put("topSkills",top);out.put("averageResumeScore",Math.round(average*10)/10.0);out.put("studentsAnalysed",studentRepo.findAllByDeletedAtIsNull().size());out.put("model","Explainable weighted rules v1");return out;
    }
    private static List<String> split(String csv){return csv==null||csv.isBlank()?List.of():Arrays.stream(csv.split(",")).map(String::trim).filter(s->!s.isBlank()).toList();}
    private static String norm(String s){return s==null?"":s.trim().toLowerCase(Locale.ROOT);}
}
