package com.dernek.yonetim.infrastructure.persistence;

import com.dernek.yonetim.domain.entity.Member;
import com.dernek.yonetim.domain.entity.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipStatusRepository extends JpaRepository<MembershipStatus, Long> {

    /** Üyenin endDate'i null olan (aktif) üyelik kaydı. */
    Optional<MembershipStatus> findByMemberAndEndDateIsNull(Member member);

    List<MembershipStatus> findByMemberOrderByStartDateDesc(Member member);

    long countByEndDateIsNull();
}
