package com.dernek.yonetim.infrastructure.persistence;

import com.dernek.yonetim.domain.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByNationalId(String nationalId);

    boolean existsByNationalIdAndMemberIdNot(String nationalId, Long excludeMemberId);

    boolean existsByMemberNumber(String memberNumber);

    boolean existsByMemberNumberAndMemberIdNot(String memberNumber, Long excludeMemberId);

    @Query("SELECT m FROM Member m WHERE " +
            "(:memberId IS NULL OR m.memberId = :memberId) AND " +
            "(:memberNo IS NULL OR :memberNo = '' OR m.memberNumber LIKE CONCAT('%', :memberNo, '%')) AND " +
            "(:nationalId IS NULL OR :nationalId = '' OR m.nationalId LIKE CONCAT('%', :nationalId, '%')) AND " +
            "(:name IS NULL OR :name = '' OR LOWER(m.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :name, '%')))")
    Page<Member> findFiltered(@Param("memberId") Long memberId,
                              @Param("memberNo") String memberNo,
                              @Param("nationalId") String nationalId,
                              @Param("name") String name,
                              Pageable pageable);

    @Query("SELECT m FROM Member m ORDER BY CAST(m.memberNumber AS long) ASC")
    Page<Member> findAllOrderByMemberNumberNumericAsc(Pageable pageable);

    @Query("SELECT m FROM Member m ORDER BY CAST(m.memberNumber AS long) DESC")
    Page<Member> findAllOrderByMemberNumberNumericDesc(Pageable pageable);

    @Query("SELECT m FROM Member m WHERE " +
            "(:memberId IS NULL OR m.memberId = :memberId) AND " +
            "(:memberNo IS NULL OR :memberNo = '' OR m.memberNumber LIKE CONCAT('%', :memberNo, '%')) AND " +
            "(:nationalId IS NULL OR :nationalId = '' OR m.nationalId LIKE CONCAT('%', :nationalId, '%')) AND " +
            "(:name IS NULL OR :name = '' OR LOWER(m.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :name, '%')))" +
            " ORDER BY CAST(m.memberNumber AS long) ASC")
    Page<Member> findFilteredOrderByMemberNumberNumericAsc(@Param("memberId") Long memberId,
                                                             @Param("memberNo") String memberNo,
                                                             @Param("nationalId") String nationalId,
                                                             @Param("name") String name,
                                                             Pageable pageable);

    @Query("SELECT m FROM Member m WHERE " +
            "(:memberId IS NULL OR m.memberId = :memberId) AND " +
            "(:memberNo IS NULL OR :memberNo = '' OR m.memberNumber LIKE CONCAT('%', :memberNo, '%')) AND " +
            "(:nationalId IS NULL OR :nationalId = '' OR m.nationalId LIKE CONCAT('%', :nationalId, '%')) AND " +
            "(:name IS NULL OR :name = '' OR LOWER(m.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :name, '%')))" +
            " ORDER BY CAST(m.memberNumber AS long) DESC")
    Page<Member> findFilteredOrderByMemberNumberNumericDesc(@Param("memberId") Long memberId,
                                                              @Param("memberNo") String memberNo,
                                                              @Param("nationalId") String nationalId,
                                                              @Param("name") String name,
                                                              Pageable pageable);
}
