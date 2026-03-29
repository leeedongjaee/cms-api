package com.malgn.domain.contents.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Schema(description = "콘텐츠 생성/수정 요청")
public class ContentsRequest {

    @NotBlank(message = "제목은 필수입니다.")
    private String title;

    private String description;
}
