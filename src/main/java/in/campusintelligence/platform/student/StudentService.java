package in.campusintelligence.platform.student;

import in.campusintelligence.platform.security.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.Locale;

@Service @Transactional
public class StudentService {
    private final StudentRepository students; private final PlatformUserRepository users; private final PasswordEncoder encoder;
    public StudentService(StudentRepository students,PlatformUserRepository users,PasswordEncoder encoder){this.students=students;this.users=users;this.encoder=encoder;}
    @Transactional(readOnly=true) public List<StudentDtos.View> list(String search){return students.findAllByDeletedAtIsNull().stream().filter(s->search==null||search.isBlank()||(s.getName()+" "+s.getEmail()+" "+s.getBranch()).toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))).map(this::view).toList();}
    @Transactional(readOnly=true) public StudentDtos.View get(Long id){return view(find(id));}
    public StudentDtos.View create(StudentDtos.Request r){
        if(r.initialPassword()==null||r.initialPassword().isBlank())throw new IllegalArgumentException("A temporary password is required when creating a student account.");
        String email=r.email().trim().toLowerCase(Locale.ROOT);
        if(students.existsByEmailIgnoreCase(email)||users.existsByEmailIgnoreCase(email))throw new IllegalArgumentException("A student account with this email already exists.");
        Student s=students.save(new Student(r.name().trim(),email,r.branch().trim(),r.cgpa(),r.graduationYear(),String.join(",",r.skills()),r.resumeScore()==null?60:r.resumeScore(),Boolean.TRUE.equals(r.verified())));
        users.save(new PlatformUser(email,r.name().trim(),encoder.encode(r.initialPassword()),Role.STUDENT,s,null));
        return view(s);
    }
    public StudentDtos.View update(Long id,StudentDtos.Request r){
        Student s=find(id); students.findByEmailIgnoreCase(r.email()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new IllegalArgumentException("A different student already uses this email.");});
        s.setName(r.name().trim());s.setEmail(r.email().trim().toLowerCase(Locale.ROOT));s.setBranch(r.branch().trim());s.setCgpa(r.cgpa());s.setGraduationYear(r.graduationYear());s.setSkillsCsv(String.join(",",r.skills()));
        s.setResumeScore(r.resumeScore()==null?s.getResumeScore():r.resumeScore());s.setVerified(Boolean.TRUE.equals(r.verified()));
        users.findByStudentProfile_IdAndDeletedAtIsNull(id).ifPresent(account->{account.setEmail(s.getEmail());account.setFullName(s.getName());});
        return view(students.save(s));
    }
    public void softDelete(Long id){Student s=find(id);s.softDelete();users.findByStudentProfile_IdAndDeletedAtIsNull(id).ifPresent(PlatformUser::softDelete);}
    public StudentDtos.View updateOwnProfile(PlatformUser actor,StudentDtos.SelfProfileRequest request){
        Student student=activeOwnProfile(actor);
        student.setName(request.name().trim());
        student.setSkillsCsv(String.join(",",request.skills().stream().map(String::trim).toList()));
        users.findByStudentProfile_IdAndDeletedAtIsNull(student.getId()).ifPresent(account->account.setFullName(student.getName()));
        return view(students.save(student));
    }
    public StudentDtos.View viewOwnProfile(PlatformUser actor){return view(activeOwnProfile(actor));}
    private Student activeOwnProfile(PlatformUser actor){
        Student student=actor.getStudentProfile();
        if(student==null||student.getDeletedAt()!=null)throw new EntityNotFoundException("An active student profile is not linked to this account.");
        return student;
    }
    public Student find(Long id){return students.findByIdAndDeletedAtIsNull(id).orElseThrow(()->new EntityNotFoundException("Student "+id+" was not found."));}
    public StudentDtos.View view(Student s){List<String> skills=s.getSkillsCsv()==null||s.getSkillsCsv().isBlank()?List.of():Arrays.stream(s.getSkillsCsv().split(",")).map(String::trim).filter(x->!x.isBlank()).toList();return new StudentDtos.View(s.getId(),s.getName(),s.getEmail(),s.getBranch(),s.getCgpa(),s.getGraduationYear(),skills,s.getResumeScore(),s.isVerified(),s.getCreatedAt());}
}
