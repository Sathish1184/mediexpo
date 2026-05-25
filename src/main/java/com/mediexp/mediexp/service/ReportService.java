package com.mediexp.mediexp.service;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.domain.MedicalReport;
import com.mediexp.mediexp.dto.ReportForm;
import com.mediexp.mediexp.repository.MedicalReportRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final MedicalReportRepository medicalReportRepository;
    private final InterpretationService interpretationService;

    public ReportService(MedicalReportRepository medicalReportRepository,
                         InterpretationService interpretationService) {
        this.medicalReportRepository = medicalReportRepository;
        this.interpretationService = interpretationService;
    }

    public List<MedicalReport> findReportsForUser(AppUser user) {
        return medicalReportRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<MedicalReport> findReportsForUser(AppUser user, String query, String reportType) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String normalizedType = reportType == null ? "" : reportType.trim().toLowerCase(Locale.ROOT);

        return findReportsForUser(user).stream()
            .filter(report -> normalizedQuery.isBlank()
                || report.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                || report.getOriginalText().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                || report.getInterpretation().toLowerCase(Locale.ROOT).contains(normalizedQuery))
            .filter(report -> normalizedType.isBlank() || "all".equals(normalizedType)
                || report.getReportType().equalsIgnoreCase(normalizedType))
            .toList();
    }

    public MedicalReport createReport(AppUser user, ReportForm reportForm) {
        MedicalReport report = new MedicalReport();
        report.setUser(user);
        report.setTitle(reportForm.getTitle().trim());
        report.setReportType(reportForm.getReportType());
        report.setOriginalText(reportForm.getOriginalText().trim());
        report.setInterpretation(
            interpretationService.interpret(reportForm.getOriginalText().trim(), reportForm.getReportType())
        );
        return medicalReportRepository.save(report);
    }

    public MedicalReport getOwnedReport(Long reportId, AppUser user) {
        return medicalReportRepository.findByIdAndUser(reportId, user)
            .orElseThrow(() -> new AccessDeniedException("Report not found for this user."));
    }

    public void deleteOwnedReport(Long reportId, AppUser user) {
        MedicalReport report = getOwnedReport(reportId, user);
        medicalReportRepository.delete(report);
    }

    public DashboardSummary summarizeReports(List<MedicalReport> reports) {
        long criticalCount = reports.stream()
            .filter(report -> containsAttentionTerms(report.getOriginalText()) || containsAttentionTerms(report.getInterpretation()))
            .count();

        long bloodTestCount = reports.stream().filter(report -> "blood-test".equalsIgnoreCase(report.getReportType())).count();
        long radiologyCount = reports.stream().filter(report -> "radiology".equalsIgnoreCase(report.getReportType())).count();
        long pathologyCount = reports.stream().filter(report -> "pathology".equalsIgnoreCase(report.getReportType())).count();

        LocalDateTime latest = reports.stream()
            .map(MedicalReport::getUpdatedAt)
            .max(LocalDateTime::compareTo)
            .orElse(null);

        return new DashboardSummary(
            reports.size(),
            criticalCount,
            bloodTestCount,
            radiologyCount,
            pathologyCount,
            latest
        );
    }

    public void seedSampleReportsForUser(AppUser user) {
        List<SampleReport> sampleReports = List.of(
            new SampleReport(
                "Annual CBC Review",
                "blood-test",
                "Hemoglobin 11.2 g/dL, RBC count 3.9 million/uL, MCV 76 fL, WBC 7,400/uL, Platelets 250,000/uL. Mild microcytic anemia pattern noted. Ferritin 10 ng/mL. Advise iron studies correlation."
            ),
            new SampleReport(
                "Chest X-Ray Follow-up",
                "radiology",
                "PA chest radiograph shows mild bibasal streaky opacities, no pleural effusion, no focal consolidation, cardiac silhouette within normal limits. Impression: mild subsegmental atelectatic changes."
            ),
            new SampleReport(
                "Thyroid Profile Summary",
                "pathology",
                "TSH 6.8 uIU/mL elevated, Free T4 low-normal at 0.9 ng/dL, Anti-TPO antibodies positive. Clinical correlation suggested for autoimmune thyroiditis."
            ),
            new SampleReport(
                "Vitamin D and B12 Screening",
                "blood-test",
                "25-hydroxy vitamin D 17 ng/mL low. Vitamin B12 248 pg/mL borderline low. Serum calcium 9.1 mg/dL within normal limits. Recommend supplementation discussion and dietary review."
            ),
            new SampleReport(
                "Urine Routine Examination",
                "pathology",
                "Urine appears slightly cloudy. Pus cells 8-10/hpf, epithelial cells 2-3/hpf, nitrite negative, protein trace, glucose negative. Suggest correlation for mild urinary tract inflammation."
            ),
            new SampleReport(
                "MRI Knee Impression",
                "radiology",
                "MRI right knee demonstrates grade 1 sprain of the medial collateral ligament, small joint effusion, and mild patellar chondromalacia. No meniscal tear seen. Cruciate ligaments intact."
            ),
            new SampleReport(
                "Liver Function Panel",
                "blood-test",
                "ALT 68 U/L elevated, AST 54 U/L elevated, total bilirubin 0.8 mg/dL normal, alkaline phosphatase 102 U/L normal. Mild transaminitis pattern. Consider medication, fatty liver, or viral causes."
            )
        );

        for (SampleReport sampleReport : sampleReports) {
            seedIfMissing(user, sampleReport.title(), sampleReport.reportType(), sampleReport.originalText());
        }
    }

    private void seedIfMissing(AppUser user, String title, String reportType, String originalText) {
        if (medicalReportRepository.existsByUserAndTitle(user, title)) {
            return;
        }

        ReportForm form = new ReportForm();
        form.setTitle(title);
        form.setReportType(reportType);
        form.setOriginalText(originalText);
        createReport(user, form);
    }

    private record SampleReport(String title, String reportType, String originalText) {
    }

    public record DashboardSummary(
        int totalReports,
        long attentionReports,
        long bloodTestReports,
        long radiologyReports,
        long pathologyReports,
        LocalDateTime latestUpdatedAt
    ) {
    }

    private boolean containsAttentionTerms(String value) {
        String normalized = value.toLowerCase(Locale.ROOT);
        return normalized.contains("elevated")
            || normalized.contains("low")
            || normalized.contains("abnormal")
            || normalized.contains("sprain")
            || normalized.contains("positive")
            || normalized.contains("inflammation");
    }
}
