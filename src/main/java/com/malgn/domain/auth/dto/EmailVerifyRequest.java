package com.malgn.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "인증번호 확인 요청")
public class EmailVerifyRequest {

    @NotBlank @Email(message = "올바른 이메일 형식이어야 합니다.")
    @Schema(example = "hong@example.com")
    private String email;

    @NotBlank
    @Size(min = 6, max = 6, message = "인증번호는 6자리여야 합니다.")
    @Schema(example = "482931")
    private String code;
}
