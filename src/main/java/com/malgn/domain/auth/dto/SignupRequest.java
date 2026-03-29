package com.malgn.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "회원가입 요청 (이메일 인증 완료 후)")
public class SignupRequest {

    @NotBlank
    @Size(min = 3, max = 50, message = "사용자명은 3자 이상 50자 이하여야 합니다.")
    @Schema(example = "hong")
    private String username;

    @NotBlank @Email(message = "올바른 이메일 형식이어야 합니다.")
    @Schema(example = "hong@example.com")
    private String email;

    @NotBlank
    @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다.")
    @Schema(example = "password123")
    private String password;
}
