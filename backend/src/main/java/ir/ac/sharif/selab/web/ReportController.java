package ir.ac.sharif.selab.web;

import ir.ac.sharif.selab.service.ReportService;
import ir.ac.sharif.selab.web.dto.CourseReportDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reports;

    public ReportController(ReportService reports) {
        this.reports = reports;
    }

    @GetMapping("/overview")
    public List<CourseReportDto> overview(
            @RequestHeader(name = "X-Demo-User-Id", required = false) Long userId) {
        return reports.overview(userId);
    }
}
