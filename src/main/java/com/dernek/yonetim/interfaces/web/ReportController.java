package com.dernek.yonetim.interfaces.web;

import com.dernek.yonetim.application.service.ReportService;
import com.dernek.yonetim.domain.entity.Member;
import com.dernek.yonetim.interfaces.web.dto.MemberListItem;
import com.dernek.yonetim.interfaces.web.dto.ReportSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "Raporlar", description = "Özet ve raporlama")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    private static String maskNationalId(String nationalId) {
        if (nationalId == null) return null;
        String digits = nationalId.replaceAll("\\D", "");
        if (digits.length() != 11) return nationalId;
        return digits.substring(0, 3) + "*****" + digits.substring(8);
    }

    @Operation(summary = "Özet rapor (toplam üye, aktif üyelik, aidat toplamı, yıla göre aidat)")
    @GetMapping("/summary")
    public ReportSummaryResponse summary() {
        return reportService.getSummary();
    }

    @Operation(summary = "Belirli yılda aidat ödememiş üyeler")
    @GetMapping("/unpaid")
    public List<MemberListItem> unpaid(@RequestParam(required = false) Integer year) {
        int y = (year != null && year > 1900) ? year : LocalDate.now().getYear();
        List<Member> members = reportService.getMembersWithoutDuesForYear(y);
        return members.stream()
                .map(m -> new MemberListItem(
                        m.getMemberId(),
                        m.getMemberNumber(),
                        m.getFirstName(),
                        m.getLastName(),
                        maskNationalId(m.getNationalId()),
                        m.getPhoneNumber()
                ))
                .collect(Collectors.toList());
    }
}
