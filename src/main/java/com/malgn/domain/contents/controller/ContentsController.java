package com.malgn.domain.contents.controller;

import com.malgn.common.response.ApiResponse;
import com.malgn.domain.contents.dto.ContentsRequest;
import com.malgn.domain.contents.dto.ContentsResponse;
import com.malgn.domain.contents.service.ContentsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contents")
@RequiredArgsConstructor
@Tag(name = "Contents", description = "콘텐츠 관리 API")
public class ContentsController {

    private final ContentsService contentsService;

    @PostMapping
    @Operation(summary = "콘텐츠 추가", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<ContentsResponse>> create(
            @Valid @RequestBody ContentsRequest request,
            Authentication authentication) {
        ContentsResponse response = contentsService.create(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("콘텐츠가 생성되었습니다.", response));
    }

    @GetMapping
    @Operation(
            summary = "콘텐츠 목록 조회",
            description = "페이징 처리. keyword 파라미터로 제목/내용 검색 가능. 인증 불필요."
    )
    public ResponseEntity<ApiResponse<Page<ContentsResponse>>> findAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdDate") String sort,
            @RequestParam(defaultValue = "0") int page) {
        return ResponseEntity.ok(ApiResponse.success(contentsService.findAll(keyword, sort, page)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "콘텐츠 상세 조회", description = "조회 시 view_count +1. 인증 불필요.")
    public ResponseEntity<ApiResponse<ContentsResponse>> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(contentsService.findById(id)));
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "콘텐츠 수정",
        description = "작성자 본인 또는 ADMIN만 가능",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<ApiResponse<ContentsResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ContentsRequest request,
            Authentication authentication) {
        ContentsResponse response = contentsService.update(id, request, authentication);
        return ResponseEntity.ok(ApiResponse.success("콘텐츠가 수정되었습니다.", response));
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "콘텐츠 삭제",
        description = "작성자 본인 또는 ADMIN만 가능",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id,
            Authentication authentication) {
        contentsService.delete(id, authentication);
        return ResponseEntity.ok(ApiResponse.success("콘텐츠가 삭제되었습니다.", null));
    }
}
