package com.dernek.yonetim.application.service;

import com.dernek.yonetim.domain.entity.Dues;
import com.dernek.yonetim.domain.entity.Member;
import com.dernek.yonetim.domain.entity.MembershipStatus;
import com.dernek.yonetim.infrastructure.persistence.DuesRepository;
import com.dernek.yonetim.infrastructure.persistence.MemberRepository;
import com.dernek.yonetim.infrastructure.persistence.MembershipStatusRepository;
import com.dernek.yonetim.interfaces.web.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Üye, üyelik ve aidat işlemleri. İş kuralları: TC tekilliği, aktif üyelik kontrolü. Aynı yıl birden fazla aidat kaydı eklenebilir.
 */
@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final MembershipStatusRepository membershipStatusRepository;
    private final DuesRepository duesRepository;

    public MemberService(MemberRepository memberRepository,
                         MembershipStatusRepository membershipStatusRepository,
                         DuesRepository duesRepository) {
        this.memberRepository = memberRepository;
        this.membershipStatusRepository = membershipStatusRepository;
        this.duesRepository = duesRepository;
    }

    private static String maskNationalId(String nationalId) {
        if (nationalId == null) return null;
        String digits = nationalId.replaceAll("\\D", "");
        if (digits.length() != 11) return nationalId;
        // 3 + 5* + 3
        return digits.substring(0, 3) + "*****" + digits.substring(8);
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByNationalId(request.getNationalId())) {
            throw new IllegalArgumentException("Bu T.C. kimlik no ile kayıtlı üye zaten var.");
        }
        if (memberRepository.existsByMemberNumber(request.getMemberNumber())) {
            throw new IllegalArgumentException("Bu üye numarası ile kayıtlı üye zaten var.");
        }
        Member member = toEntity(request, new Member());
        member = memberRepository.save(member);
        return toResponse(member);
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + id));
        return toResponse(member);
    }

    /**
     * Sayfalanmış üye listesi (filtre yok).
     */
    @Transactional(readOnly = true)
    public MemberPageResponse listPage(Pageable pageable) {
        Page<Member> page = memberRepository.findAll(pageable);
        List<MemberListItem> content = page.getContent().stream()
                .map(m -> new MemberListItem(
                        m.getMemberId(),
                        m.getMemberNumber(),
                        m.getFirstName(),
                        m.getLastName(),
                        maskNationalId(m.getNationalId()),
                        m.getPhoneNumber()
                ))
                .collect(Collectors.toList());
        return new MemberPageResponse(content, page.getTotalElements(), page.getTotalPages(), page.getNumber(), page.getSize());
    }

    @Transactional(readOnly = true)
    public MemberPageResponse listPageOrderByMemberNumberNumeric(Pageable pageable, boolean asc) {
        Page<Member> page = asc
                ? memberRepository.findAllOrderByMemberNumberNumericAsc(pageable)
                : memberRepository.findAllOrderByMemberNumberNumericDesc(pageable);

        List<MemberListItem> content = page.getContent().stream()
                .map(m -> new MemberListItem(
                        m.getMemberId(),
                        m.getMemberNumber(),
                        m.getFirstName(),
                        m.getLastName(),
                        maskNationalId(m.getNationalId()),
                        m.getPhoneNumber()
                ))
                .collect(Collectors.toList());
        return new MemberPageResponse(content, page.getTotalElements(), page.getTotalPages(), page.getNumber(), page.getSize());
    }

    /**
     * Üye numarası, TC veya isimle filtreleyerek sayfalanmış listeler.
     */
    @Transactional(readOnly = true)
    public MemberPageResponse listFilteredPage(Long memberId, String memberNo, String nationalId, String name, Pageable pageable) {
        String nat = (nationalId != null && !nationalId.isBlank()) ? nationalId.trim() : null;
        String noTrim = (memberNo != null && !memberNo.isBlank()) ? memberNo.trim() : null;
        String nameTrim = (name != null && !name.isBlank()) ? name.trim() : null;
        Page<Member> page = memberRepository.findFiltered(memberId, noTrim, nat, nameTrim, pageable);
        List<MemberListItem> content = page.getContent().stream()
                .map(m -> new MemberListItem(
                        m.getMemberId(),
                        m.getMemberNumber(),
                        m.getFirstName(),
                        m.getLastName(),
                        maskNationalId(m.getNationalId()),
                        m.getPhoneNumber()
                ))
                .collect(Collectors.toList());
        return new MemberPageResponse(content, page.getTotalElements(), page.getTotalPages(), page.getNumber(), page.getSize());
    }

    @Transactional(readOnly = true)
    public MemberPageResponse listFilteredPageOrderByMemberNumberNumeric(Long memberId,
                                                                             String memberNo,
                                                                             String nationalId,
                                                                             String name,
                                                                             Pageable pageable,
                                                                             boolean asc) {
        String nat = (nationalId != null && !nationalId.isBlank()) ? nationalId.trim() : null;
        String noTrim = (memberNo != null && !memberNo.isBlank()) ? memberNo.trim() : null;
        String nameTrim = (name != null && !name.isBlank()) ? name.trim() : null;

        Page<Member> page = asc
                ? memberRepository.findFilteredOrderByMemberNumberNumericAsc(memberId, noTrim, nat, nameTrim, pageable)
                : memberRepository.findFilteredOrderByMemberNumberNumericDesc(memberId, noTrim, nat, nameTrim, pageable);

        List<MemberListItem> content = page.getContent().stream()
                .map(m -> new MemberListItem(
                        m.getMemberId(),
                        m.getMemberNumber(),
                        m.getFirstName(),
                        m.getLastName(),
                        maskNationalId(m.getNationalId()),
                        m.getPhoneNumber()
                ))
                .collect(Collectors.toList());
        return new MemberPageResponse(content, page.getTotalElements(), page.getTotalPages(), page.getNumber(), page.getSize());
    }

    @Transactional
    public void delete(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + id));
        memberRepository.delete(member);
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + id));
        if (memberRepository.existsByNationalIdAndMemberIdNot(request.getNationalId(), id)) {
            throw new IllegalArgumentException("Bu T.C. kimlik no başka bir üyede kayıtlı.");
        }
        if (memberRepository.existsByMemberNumberAndMemberIdNot(request.getMemberNumber(), id)) {
            throw new IllegalArgumentException("Bu üye numarası başka bir üyede kayıtlı.");
        }
        member = toEntity(request, member);
        member = memberRepository.save(member);
        return toResponse(member);
    }

    @Transactional
    public MembershipResponse addMembership(Long memberId, MembershipRequest request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("Çıkış tarihi, giriş tarihinden önce olamaz.");
        }
        membershipStatusRepository.findByMemberAndEndDateIsNull(member)
                .ifPresent(active -> {
                    throw new IllegalArgumentException("Bu üyenin zaten aktif üyeliği var. Önce çıkış tarihi girin.");
                });
        MembershipStatus ms = new MembershipStatus();
        ms.setMember(member);
        ms.setStartDate(request.getStartDate());
        ms.setEndDate(request.getEndDate());
        ms.setNotes(request.getNotes());
        ms = membershipStatusRepository.save(ms);
        return new MembershipResponse(ms.getMembershipId(), member.getMemberId(), ms.getStartDate(), ms.getEndDate(), ms.getNotes());
    }

    @Transactional(readOnly = true)
    public List<MembershipResponse> getMemberships(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        return membershipStatusRepository.findByMemberOrderByStartDateDesc(member).stream()
                .map(ms -> new MembershipResponse(ms.getMembershipId(), member.getMemberId(), ms.getStartDate(), ms.getEndDate(), ms.getNotes()))
                .collect(Collectors.toList());
    }

    @Transactional
    public MembershipResponse updateMembership(Long memberId, Long membershipId, MembershipRequest request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        MembershipStatus ms = membershipStatusRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Üyelik kaydı bulunamadı: " + membershipId));
        if (!ms.getMember().getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("Üyelik kaydı bu üyeye ait değil.");
        }
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("Çıkış tarihi, giriş tarihinden önce olamaz.");
        }
        ms.setStartDate(request.getStartDate());
        ms.setEndDate(request.getEndDate());
        ms.setNotes(request.getNotes());
        ms = membershipStatusRepository.save(ms);
        return new MembershipResponse(ms.getMembershipId(), member.getMemberId(), ms.getStartDate(), ms.getEndDate(), ms.getNotes());
    }

    @Transactional
    public void deleteMembership(Long memberId, Long membershipId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        MembershipStatus ms = membershipStatusRepository.findById(membershipId)
                .orElseThrow(() -> new IllegalArgumentException("Üyelik kaydı bulunamadı: " + membershipId));
        if (!ms.getMember().getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("Üyelik kaydı bu üyeye ait değil.");
        }
        membershipStatusRepository.delete(ms);
    }

    @Transactional
    public DuesResponse addDues(Long memberId, DuesRequest request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        Dues dues = new Dues();
        dues.setMember(member);
        dues.setYear(request.getYear());
        dues.setReceiptDate(request.getReceiptDate());
        dues.setSequenceNo(request.getSequenceNo());
        dues.setAmount(request.getAmount());
        dues = duesRepository.save(dues);
        return new DuesResponse(dues.getDueId(), member.getMemberId(), dues.getYear(), dues.getReceiptDate(), dues.getSequenceNo(), dues.getAmount());
    }

    @Transactional(readOnly = true)
    public List<DuesResponse> getDues(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        return duesRepository.findByMemberOrderByYearDescReceiptDateDesc(member).stream()
                .map(d -> new DuesResponse(d.getDueId(), member.getMemberId(), d.getYear(), d.getReceiptDate(), d.getSequenceNo(), d.getAmount()))
                .collect(Collectors.toList());
    }

    @Transactional
    public DuesResponse updateDues(Long memberId, Long dueId, DuesRequest request) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        Dues dues = duesRepository.findById(dueId)
                .orElseThrow(() -> new IllegalArgumentException("Aidat kaydı bulunamadı: " + dueId));
        if (!dues.getMember().getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("Aidat kaydı bu üyeye ait değil.");
        }
        dues.setYear(request.getYear());
        dues.setReceiptDate(request.getReceiptDate());
        dues.setSequenceNo(request.getSequenceNo());
        dues.setAmount(request.getAmount());
        dues = duesRepository.save(dues);
        return new DuesResponse(dues.getDueId(), member.getMemberId(), dues.getYear(), dues.getReceiptDate(), dues.getSequenceNo(), dues.getAmount());
    }

    @Transactional
    public void deleteDues(Long memberId, Long dueId) {
        memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Üye bulunamadı: " + memberId));
        Dues dues = duesRepository.findById(dueId)
                .orElseThrow(() -> new IllegalArgumentException("Aidat kaydı bulunamadı: " + dueId));
        if (!dues.getMember().getMemberId().equals(memberId)) {
            throw new IllegalArgumentException("Aidat kaydı bu üyeye ait değil.");
        }
        duesRepository.delete(dues);
    }

    private static Member toEntity(MemberRequest r, Member m) {
        m.setFirstName(r.getFirstName());
        m.setLastName(r.getLastName());
        m.setNationalId(r.getNationalId());
        m.setMemberNumber(r.getMemberNumber());
        m.setNationality(r.getNationality());
        m.setFatherName(r.getFatherName());
        m.setMotherName(r.getMotherName());
        m.setGender(r.getGender());
        m.setOccupation(r.getOccupation());
        m.setEmail(r.getEmail());
        m.setPhoneNumber(r.getPhoneNumber());
        m.setDecisionInfo(r.getDecisionInfo());
        m.setBirthDate(r.getBirthDate());
        m.setAddress(r.getAddress());
        m.setPhotoUrl(r.getPhotoUrl());
        return m;
    }

    private static MemberResponse toResponse(Member m) {
        return new MemberResponse(m.getMemberId(), m.getMemberNumber(), m.getFirstName(), m.getLastName(), maskNationalId(m.getNationalId()),
                m.getNationality(), m.getFatherName(), m.getMotherName(), m.getGender(), m.getOccupation(),
                m.getEmail(), m.getPhoneNumber(), m.getDecisionInfo(), m.getBirthDate(), m.getAddress(), m.getPhotoUrl());
    }
}
