package web.financialmanagement.controller;

import io.github.wimdeblauwe.htmx.spring.boot.mvc.HtmxRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import web.financialmanagement.dto.report.MonthlyReportRequest;
import web.financialmanagement.dto.transaction.MonthOption;
import web.financialmanagement.service.ReportService;

import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly")
    public String openMonthlyForm(Model model, HtmxRequest htmxRequest) {
        LocalDate today = LocalDate.now();
        model.addAttribute("monthlyReportRequest", new MonthlyReportRequest(today.getMonthValue(), today.getYear()));
        model.addAttribute("months", MonthOption.all());

        return htmxRequest.isHtmxRequest() ? "reports/monthly :: conteudo" : "reports/monthly";
    }

    @GetMapping("/monthly/pdf")
    public ResponseEntity<byte[]> generateMonthlyReport(MonthlyReportRequest request) {
        LocalDate today = LocalDate.now();
        boolean validMonth = request.month() != null && request.month() >= 1 && request.month() <= 12;
        int month = validMonth ? request.month() : today.getMonthValue();
        int year = request.year() != null ? request.year() : today.getYear();

        logger.info("Generating monthly report for {}/{}", month, year);
        byte[] report = reportService.generateMonthlyReport(month, year);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=relatorio-mensal-%d-%02d.pdf".formatted(year, month))
                .body(report);
    }
}
