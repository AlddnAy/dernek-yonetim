package com.dernek.yonetim.infrastructure.persistence;

import com.dernek.yonetim.domain.entity.Dues;
import com.dernek.yonetim.domain.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DuesRepository extends JpaRepository<Dues, Long> {

    List<Dues> findByMemberOrderByYearDescReceiptDateDesc(Member member);

    Optional<Dues> findByMemberAndYear(Member member, Integer year);

    @Query("SELECT d.year, COUNT(d), COALESCE(SUM(d.amount), 0) FROM Dues d GROUP BY d.year ORDER BY d.year DESC")
    List<Object[]> findDuesSummaryByYear();

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Dues d")
    BigDecimal sumTotalAmount();

    @Query("SELECT m FROM Member m WHERE " +
            "EXISTS (SELECT ms FROM MembershipStatus ms WHERE ms.member = m " +
            "AND EXTRACT(YEAR FROM ms.startDate) <= :year " +
            "AND (ms.endDate IS NULL OR EXTRACT(YEAR FROM ms.endDate) >= :year)) " +
            "AND NOT EXISTS (SELECT d FROM Dues d WHERE d.member = m AND d.year = :year)")
    List<Member> findMembersWithoutDuesForYear(@Param("year") Integer year);
}
