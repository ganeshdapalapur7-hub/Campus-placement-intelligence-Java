package in.campusintelligence.platform.config;

import in.campusintelligence.platform.student.*;
import in.campusintelligence.platform.company.*;
import in.campusintelligence.platform.drive.*;
import in.campusintelligence.platform.application.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.annotation.Order;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DemoDataInitializer {
    @Bean @Order(1) CommandLineRunner seedDemoData(StudentRepository students,CompanyRepository companies,DriveRepository drives,ApplicationRepository apps,Environment env){
        return args -> {
            if (!Boolean.parseBoolean(env.getProperty("app.demo-data.enabled","true")) || students.count()>0) return;
            Company c1=companies.save(new Company("Vertex Labs","Technology","Bengaluru","https://example.com","Product engineering and cloud platforms."));
            Company c2=companies.save(new Company("Northstar Systems","IT Services","Mysuru","https://example.com","Enterprise software and digital transformation."));
            Company c3=companies.save(new Company("Aether Analytics","AI & Data","Hyderabad","https://example.com","Applied AI, analytics and data products."));
            Company c4=companies.save(new Company("BluePeak Finance","FinTech","Pune","https://example.com","Digital banking and financial technology."));
            Company c5=companies.save(new Company("Orbit Mobility","Mobility","Chennai","https://example.com","Connected mobility and embedded software."));

            Student s1=students.save(new Student("Aarav Kumar","aarav.kumar@example.edu","CSE",8.7,2027,"Java,Spring Boot,SQL,REST API,Git,React",88,true));
            Student s2=students.save(new Student("Diya Sharma","diya.sharma@example.edu","ISE",9.1,2027,"Python,Machine Learning,SQL,Pandas,Scikit-learn",94,true));
            Student s3=students.save(new Student("Rohan Nair","rohan.nair@example.edu","CSE",7.8,2027,"Java,DSA,MySQL,Git,Spring Boot",76,true));
            Student s4=students.save(new Student("Ananya Rao","ananya.rao@example.edu","ECE",8.3,2027,"C++,Python,Embedded C,IoT,Communication",81,true));
            Student s5=students.save(new Student("Kabir Patel","kabir.patel@example.edu","ISE",7.2,2027,"JavaScript,React,Node.js,HTML,CSS",68,false));
            Student s6=students.save(new Student("Meera Iyer","meera.iyer@example.edu","CSE",9.4,2027,"Java,Spring Boot,Microservices,Docker,AWS,SQL",96,true));
            Student s7=students.save(new Student("Ishaan Das","ishaan.das@example.edu","AIML",8.1,2027,"Python,Deep Learning,TensorFlow,SQL,Statistics",84,true));
            Student s8=students.save(new Student("Sara Fernandes","sara.fernandes@example.edu","CSE",6.9,2027,"Java,SQL,HTML,CSS,Git",61,false));
            Student s9=students.save(new Student("Aditya Kulkarni","aditya.k@example.edu","ECE",8.8,2027,"Python,Java,C++,Linux,Networking",86,true));
            Student s10=students.save(new Student("Nisha Shetty","nisha.shetty@example.edu","ISE",8.5,2027,"Java,Spring Boot,PostgreSQL,REST API,Git",90,true));
            Student s11=students.save(new Student("Vikram Joshi","vikram.joshi@example.edu","CSE",7.5,2027,"Python,SQL,Power BI,Excel,Statistics",72,true));
            Student s12=students.save(new Student("Pooja Menon","pooja.menon@example.edu","AIML",8.9,2027,"Python,Machine Learning,NLP,PyTorch,SQL",92,true));

            PlacementDrive d1=drives.save(new PlacementDrive("Graduate Software Engineer",c1,"Backend Engineer",new BigDecimal("8.50"),7.0,"CSE,ISE,ECE","Java,Spring Boot,SQL,REST API",LocalDate.now().plusDays(18),DriveStatus.OPEN,"Build scalable APIs and product features."));
            PlacementDrive d2=drives.save(new PlacementDrive("AI Associate Engineer",c3,"AI / ML Engineer",new BigDecimal("10.00"),8.0,"CSE,ISE,AIML","Python,Machine Learning,SQL,Statistics",LocalDate.now().plusDays(25),DriveStatus.OPEN,"Work on applied machine learning and analytics."));
            PlacementDrive d3=drives.save(new PlacementDrive("Full Stack Developer",c2,"Full Stack Developer",new BigDecimal("6.80"),6.5,"CSE,ISE","JavaScript,React,HTML,CSS,REST API",LocalDate.now().plusDays(12),DriveStatus.OPEN,"Develop modern web applications."));
            PlacementDrive d4=drives.save(new PlacementDrive("Cloud Platform Associate",c1,"Cloud Engineer",new BigDecimal("9.20"),7.5,"CSE,ISE,ECE","Java,Docker,AWS,Microservices,Git",LocalDate.now().plusDays(30),DriveStatus.OPEN,"Support cloud-native services and platform tooling."));
            PlacementDrive d5=drives.save(new PlacementDrive("Data Analyst Graduate",c3,"Data Analyst",new BigDecimal("7.20"),7.0,"CSE,ISE,AIML","Python,SQL,Pandas,Power BI,Statistics",LocalDate.now().plusDays(21),DriveStatus.OPEN,"Turn complex datasets into useful insights."));
            PlacementDrive d6=drives.save(new PlacementDrive("Embedded Software Trainee",c5,"Embedded Engineer",new BigDecimal("6.50"),7.5,"ECE,EEE","C++,Embedded C,IoT,Linux",LocalDate.now().plusDays(34),DriveStatus.OPEN,"Work on embedded software and connected devices."));
            PlacementDrive d7=drives.save(new PlacementDrive("FinTech Java Developer",c4,"Java Developer",new BigDecimal("8.00"),7.0,"CSE,ISE","Java,Spring Boot,PostgreSQL,REST API,Git",LocalDate.now().plusDays(15),DriveStatus.OPEN,"Create secure financial services and APIs."));
            PlacementDrive d8=drives.save(new PlacementDrive("Associate Software Intern",c2,"Software Engineer",new BigDecimal("4.80"),6.0,"CSE,ISE,ECE,AIML","Java,Python,SQL,Git",LocalDate.now().plusDays(45),DriveStatus.UPCOMING,"Entry-level software engineering opportunity."));

            apps.save(new PlacementApplication(s1,d1)); apps.save(new PlacementApplication(s2,d2));
            apps.save(new PlacementApplication(s3,d1)); apps.save(new PlacementApplication(s4,d6));
            apps.save(new PlacementApplication(s5,d3)); apps.save(new PlacementApplication(s6,d4));
            apps.save(new PlacementApplication(s7,d2)); apps.save(new PlacementApplication(s8,d8));
            apps.save(new PlacementApplication(s9,d6)); apps.save(new PlacementApplication(s10,d7));
            apps.save(new PlacementApplication(s11,d5)); apps.save(new PlacementApplication(s12,d2));
            apps.save(new PlacementApplication(s1,d7)); apps.save(new PlacementApplication(s6,d1));
            apps.flush();
            List<PlacementApplication> all=apps.findAll();
            if(all.size()>0) all.get(0).setStatus(ApplicationStatus.SHORTLISTED);
            if(all.size()>1) all.get(1).setStatus(ApplicationStatus.INTERVIEW);
            if(all.size()>2) all.get(2).setStatus(ApplicationStatus.OFFERED);
            if(all.size()>3) all.get(3).setStatus(ApplicationStatus.REJECTED);
            apps.saveAll(all);
        };
    }
}
