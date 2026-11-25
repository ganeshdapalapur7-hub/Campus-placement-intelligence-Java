package in.campusintelligence.platform.reports;

import in.campusintelligence.platform.application.ApplicationRepository;
import in.campusintelligence.platform.application.PlacementApplication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class ReportService {
    private static final String HEADER = "application_id,student_name,drive,company,role,status,applied_at";
    private final ApplicationRepository applications;

    public ReportService(ApplicationRepository applications) {
        this.applications = applications;
    }

    @Transactional(readOnly = true)
    public byte[] applicationsCsv() {
        List<PlacementApplication> rows = applications.findAll().stream()
                .sorted((left, right) -> right.getAppliedAt().compareTo(left.getAppliedAt()))
                .toList();
        StringBuilder csv = new StringBuilder(HEADER).append("\r\n");
        for (PlacementApplication application : rows) {
            csv.append(application.getId()).append(',')
                    .append(cell(application.getStudent().getName())).append(',')
                    .append(cell(application.getDrive().getTitle())).append(',')
                    .append(cell(application.getDrive().getCompany().getName())).append(',')
                    .append(cell(application.getDrive().getRole())).append(',')
                    .append(cell(application.getStatus().name())).append(',')
                    .append(cell(application.getAppliedAt().toString())).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String cell(String value) {
        String safe = value == null ? "" : value;
        if (!safe.isEmpty() && "=+-@".indexOf(safe.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
