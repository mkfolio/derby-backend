package iosolution.com.derby.controller.reporting;

import iosolution.com.derby.service.reporting.ProfitPerFIghtService;
import iosolution.com.derby.service.reporting.ProfitReportPdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profitReportPdf")
public class ProfitReportController {

    @Autowired
    private ProfitReportPdfService profitReportPdfService;

    @GetMapping("/profit-per-fight/{eventId}")
    public ResponseEntity<byte[]> getProfitPerFightReport(@PathVariable int eventId) {
        byte[] reportBytes = profitReportPdfService.generateProfitPerFightReport(eventId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=profit-per-fight-report-event-" + eventId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(reportBytes);
    }
}
