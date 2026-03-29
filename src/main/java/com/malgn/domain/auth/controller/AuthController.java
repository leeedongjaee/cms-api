package com.malgn.domain.auth.controller;

import com.malgn.common.response.ApiResponse;
import com.malgn.domain.auth.dto.*;
import com.malgn.domain.auth.service.AuthService;
import com.malgn.domain.auth.service.EmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "인증 API")
public class AuthController {

    private final AuthService authService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/send-code")
    @Operation(
        summary = "1단계: 인증번호 발송",
        description = "이메일로 6자리 인증번호를 발송합니다. 유효시간: 10분. 재발송 시 이전 코드 무효화."
    )
    public ResponseEntity<ApiResponse<Void>> sendCode(
            @Valid @RequestBody EmailSendRequest request) {
        emailVerificationService.sendCode(request.getEmail());
        return ResponseEntity.ok(
                ApiResponse.success("인증번호가 발송되었습니다. 이메일을 확인해 주세요. (유효시간: 10분)", null));
    }

    @PostMapping("/verify-code")
    @Operation(
        summary = "2단계: 인증번호 확인",
        description = "발송된 6자리 인증번호를 검증합니다."
    )
    public ResponseEntity<ApiResponse<Void>> verifyCode(
            @Valid @RequestBody EmailVerifyRequest request) {
        emailVerificationService.verifyCode(request.getEmail(), request.getCode());
        return ResponseEntity.ok(
                ApiResponse.success("이메일 인증이 완료되었습니다. 회원가입을 진행해 주세요.", null));
    }

    @PostMapping("/signup")
    @Operation(
        summary = "3단계: 회원가입",
        description = "이메일 인증 완료 후 사용자명·비밀번호를 입력하여 가입합니다. 역할: USER"
    )
    public ResponseEntity<ApiResponse<Void>> signup(
            @Valid @RequestBody SignupRequest request) {
        authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("회원가입이 완료되었습니다.", null));
    }

    @PostMapping("/login")
    @Operation(summary = "로그인", description = "JWT 액세스 토큰을 발급받습니다.")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request)));
    }

    @PostMapping("/logout")
    @Operation(
            summary = "로그아웃",
            description = "JWT는 Stateless 방식으로 서버에서 토큰을 무효화하지 않습니다. 클라이언트에서 토큰을 삭제해주세요.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.success("로그아웃 되었습니다. 클라이언트에서 토큰을 삭제해주세요.", null));
    }
}
