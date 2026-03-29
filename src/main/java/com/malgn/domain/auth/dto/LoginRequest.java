package com.malgn.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "로그인 요청")
public class LoginRequest {

    @NotBlank(message = "이메일은 필수입니다.")
    @Schema(example = "hong@example.com")
    private String email;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Schema(example = "admin1234")
    private String password;
}
