package com.dernek.yonetim.application.service;

import com.dernek.yonetim.domain.entity.Member;
import com.dernek.yonetim.infrastructure.persistence.DuesRepository;
import com.dernek.yonetim.infrastructure.persistence.MemberRepository;
import com.dernek.yonetim.infrastructure.persistence.MembershipStatusRepository;
import com.dernek.yonetim.interfaces.web.dto.ReportSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Raporlama / özet verileri.
 */
@Service
public class ReportService {

    private final MemberRepository memberRepository;
    private final MembershipStatusRepository membershipStatusRepository;
    private final DuesRepository duesRepository;

    public ReportService(MemberRepository memberRepository,
                         MembershipStatusRepository membershipStatusRepository,
                         DuesRepository duesRepository) {
        this.memberRepository = memberRepository;
        this.membershipStatusRepository = membershipStatusRepository;
        this.duesRepository = duesRepository;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse getSummary() {
        long totalMembers = memberRepository.count();
        long activeMemberships = membershipStatusRepository.countByEndDateIsNull();
        BigDecimal totalDuesAmount = duesRepository.sumTotalAmount();
        List<Object[]> rows = duesRepository.findDuesSummaryByYear();
        List<ReportSummaryResponse.DuesByYearItem> duesByYear = rows.stream()
                .map(row -> new ReportSummaryResponse.DuesByYearItem(
                        (Integer) row[0],
                        (Long) row[1],
                        (BigDecimal) row[2]
                ))
                .collect(Collectors.toList());
        return new ReportSummaryResponse(totalMembers, activeMemberships, totalDuesAmount, duesByYear);
    }

    @Transactional(readOnly = true)
    public List<Member> getMembersWithoutDuesForYear(int year) {
        return duesRepository.findMembersWithoutDuesForYear(year);
    }
}
