package com.dernek.yonetim.interfaces.web;

import com.dernek.yonetim.application.service.MemberService;
import com.dernek.yonetim.interfaces.web.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Tag(name = "Üyeler", description = "Üye CRUD, üyelik ve aidat işlemleri")
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @Operation(summary = "Üyeleri sayfalanmış listele (varsayılan 20, filtre: üye no, TC, isim)")
    @GetMapping
    public MemberPageResponse list(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "20") int size,
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) String nationalId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false, defaultValue = "memberNumber") String sort,
            @RequestParam(required = false, defaultValue = "asc") String dir
    ) {
        int s = Math.min(Math.max(size, 1), 100);
        boolean asc = !"desc".equalsIgnoreCase(dir);

        String sortKey = sort == null ? "" : sort.trim().toLowerCase();
        boolean memberNumberNumericSort =
                "membernumber".equals(sortKey) ||
                        "memberno".equals(sortKey) ||
                        "member_no".equals(sortKey);

        Pageable pageable = PageRequest.of(page, s);

        boolean hasFilters = memberId != null || (memberNo != null && !memberNo.isBlank()) ||
                (nationalId != null && !nationalId.isBlank()) || (name != null && !name.isBlank());

        if (memberNumberNumericSort) {
            if (hasFilters) {
                return memberService.listFilteredPageOrderByMemberNumberNumeric(memberId, memberNo, nationalId, name, pageable, asc);
            }
            return memberService.listPageOrderByMemberNumberNumeric(pageable, asc);
        }

        Pageable pageableWithSort = buildPageable(page, size, sort, dir);
        if (hasFilters) {
            return memberService.listFilteredPage(memberId, memberNo, nationalId, name, pageableWithSort);
        }
        return memberService.listPage(pageableWithSort);
    }

    /** Sadece whitelist alanlar; aksi halde üye no artan. */
    private static Pageable buildPageable(int page, int size, String sortKey, String dir) {
        int s = Math.min(Math.max(size, 1), 100);
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String key = sortKey == null ? "" : sortKey.trim().toLowerCase();
        Sort sort;
        switch (key) {
            case "name":
                sort = Sort.by(direction, "firstName", "lastName");
                break;
            case "nationalid":
            case "tc":
                sort = Sort.by(direction, "nationalId");
                break;
            case "memberid":
            case "id":
                sort = Sort.by(direction, "memberId");
                break;
            case "membernumber":
            case "memberno":
            default:
                sort = Sort.by(direction, "memberNumber");
                break;
        }
        return PageRequest.of(page, s, sort);
    }

    @Operation(summary = "Üye sil (ilişkili üyelik ve aidat kayıtları da silinir)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            memberService.delete(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) return ResponseEntity.notFound().build();
            return ResponseEntity.badRequest().build();
        }
    }

    @Operation(summary = "Üye detayı getir")
    @GetMapping("/{id}")
    public ResponseEntity<MemberResponse> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(memberService.getById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Yeni üye ekle")
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody MemberRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(memberService.create(request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Üye bilgisini güncelle")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @Valid @RequestBody MemberRequest request) {
        try {
            return ResponseEntity.ok(memberService.update(id, request));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Üyeliğe kabul / üyelik kaydı ekle")
    @PostMapping("/{id}/membership")
    public ResponseEntity<?> addMembership(@PathVariable Long id, @Valid @RequestBody MembershipRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(memberService.addMembership(id, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Üyenin üyelik kayıtlarını listele")
    @GetMapping("/{id}/membership")
    public ResponseEntity<?> getMemberships(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(memberService.getMemberships(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Üyelik kaydını güncelle")
    @PutMapping("/{id}/membership/{membershipId}")
    public ResponseEntity<?> updateMembership(
            @PathVariable Long id,
            @PathVariable Long membershipId,
            @Valid @RequestBody MembershipRequest request
    ) {
        try {
            return ResponseEntity.ok(memberService.updateMembership(id, membershipId, request));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Üyelik kaydını sil")
    @DeleteMapping("/{id}/membership/{membershipId}")
    public ResponseEntity<Void> deleteMembership(@PathVariable Long id, @PathVariable Long membershipId) {
        try {
            memberService.deleteMembership(id, membershipId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Aidat kaydı ekle")
    @PostMapping("/{id}/dues")
    public ResponseEntity<?> addDues(@PathVariable Long id, @Valid @RequestBody DuesRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(memberService.addDues(id, request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Üyenin aidat kayıtlarını listele")
    @GetMapping("/{id}/dues")
    public ResponseEntity<?> getDues(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(memberService.getDues(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Aidat kaydını güncelle")
    @PutMapping("/{id}/dues/{dueId}")
    public ResponseEntity<?> updateDues(
            @PathVariable Long id,
            @PathVariable Long dueId,
            @Valid @RequestBody DuesRequest request
    ) {
        try {
            return ResponseEntity.ok(memberService.updateDues(id, dueId, request));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @Operation(summary = "Aidat kaydını sil")
    @DeleteMapping("/{id}/dues/{dueId}")
    public ResponseEntity<Void> deleteDues(@PathVariable Long id, @PathVariable Long dueId) {
        try {
            memberService.deleteDues(id, dueId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("bulunamadı")) return ResponseEntity.notFound().build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
