package com.malgn.domain.contents;

import com.malgn.common.exception.ForbiddenException;
import com.malgn.common.exception.ResourceNotFoundException;
import com.malgn.domain.contents.dto.ContentsRequest;
import com.malgn.domain.contents.dto.ContentsResponse;
import com.malgn.domain.contents.entity.Contents;
import com.malgn.domain.contents.repository.ContentsRepository;
import com.malgn.domain.contents.service.ContentsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ContentsServiceTest {

    @Mock ContentsRepository contentsRepository;
    @InjectMocks ContentsService contentsService;

    private Contents contents;

    @BeforeEach
    void setUp() {
        contents = Contents.builder()
                .title("테스트 제목")
                .description("테스트 내용")
                .createdBy("user1")
                .build();
    }

    @Test
    @DisplayName("콘텐츠 생성 성공")
    void create_success() {
        given(contentsRepository.save(any())).willReturn(contents);
        ContentsResponse response = contentsService.create(new ContentsRequest(), "user1");
        assertThat(response.getCreatedBy()).isEqualTo("user1");
    }

    @Test
    @DisplayName("존재하지 않는 콘텐츠 조회 시 예외")
    void findById_notFound() {
        given(contentsRepository.findById(999L)).willReturn(Optional.empty());
        assertThatThrownBy(() -> contentsService.findById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("작성자 본인은 수정 가능")
    void update_success_owner() {
        given(contentsRepository.findById(1L)).willReturn(Optional.of(contents));
        Authentication owner = new UsernamePasswordAuthenticationToken("user1", null,
                List.of(new SimpleGrantedAuthority("USER")));
        assertThatNoException().isThrownBy(() -> contentsService.update(1L, new ContentsRequest(), owner));
    }

    @Test
    @DisplayName("ADMIN은 타인 콘텐츠 수정 가능")
    void update_success_admin() {
        given(contentsRepository.findById(1L)).willReturn(Optional.of(contents));
        Authentication admin = new UsernamePasswordAuthenticationToken("admin", null,
                List.of(new SimpleGrantedAuthority("ADMIN")));
        assertThatNoException().isThrownBy(() -> contentsService.update(1L, new ContentsRequest(), admin));
    }

    @Test
    @DisplayName("타인 USER는 수정 불가")
    void update_forbidden() {
        given(contentsRepository.findById(1L)).willReturn(Optional.of(contents));
        Authentication other = new UsernamePasswordAuthenticationToken("other", null,
                List.of(new SimpleGrantedAuthority("USER")));
        assertThatThrownBy(() -> contentsService.update(1L, new ContentsRequest(), other))
                .isInstanceOf(ForbiddenException.class);
    }
}
