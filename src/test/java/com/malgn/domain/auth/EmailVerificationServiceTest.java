package com.malgn.domain.auth;

import com.malgn.common.exception.DuplicateException;
import com.malgn.common.exception.EmailVerificationException;
import com.malgn.domain.auth.service.EmailService;
import com.malgn.domain.auth.service.EmailVerificationService;
import com.malgn.domain.user.entity.EmailVerification;
import com.malgn.domain.user.repository.EmailVerificationRepository;
import com.malgn.domain.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    @Mock EmailVerificationRepository verificationRepository;
    @Mock UserRepository userRepository;
    @Mock EmailService emailService;
    @InjectMocks EmailVerificationService emailVerificationService;

    private void setFields() {
        ReflectionTestUtils.setField(emailVerificationService, "expirationMinutes", 10);
        ReflectionTestUtils.setField(emailVerificationService, "codeLength", 6);
    }

    @Test
    @DisplayName("이미 가입된 이메일로 코드 발송 시 예외")
    void sendCode_duplicateEmail() {
        given(userRepository.existsByEmail("dup@test.com")).willReturn(true);
        assertThatThrownBy(() -> emailVerificationService.sendCode("dup@test.com"))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    @DisplayName("만료된 코드 검증 시 예외")
    void verifyCode_expired() {
        setFields();
        EmailVerification ev = EmailVerification.builder()
                .email("test@test.com").code("123456")
                .expiresAt(LocalDateTime.now().minusMinutes(1)).build();
        given(verificationRepository.findTopByEmailAndVerifiedFalseOrderByCreatedAtDesc("test@test.com"))
                .willReturn(Optional.of(ev));

        assertThatThrownBy(() -> emailVerificationService.verifyCode("test@test.com", "123456"))
                .isInstanceOf(EmailVerificationException.class)
                .hasMessageContaining("만료");
    }

    @Test
    @DisplayName("잘못된 코드 검증 시 예외")
    void verifyCode_wrongCode() {
        setFields();
        EmailVerification ev = EmailVerification.builder()
                .email("test@test.com").code("123456")
                .expiresAt(LocalDateTime.now().plusMinutes(10)).build();
        given(verificationRepository.findTopByEmailAndVerifiedFalseOrderByCreatedAtDesc("test@test.com"))
                .willReturn(Optional.of(ev));

        assertThatThrownBy(() -> emailVerificationService.verifyCode("test@test.com", "999999"))
                .isInstanceOf(EmailVerificationException.class)
                .hasMessageContaining("올바르지 않습니다");
    }

    @Test
    @DisplayName("인증 미완료 이메일로 가입 시도 시 예외")
    void assertVerified_notVerified() {
        given(verificationRepository.existsVerifiedByEmail("test@test.com")).willReturn(false);
        assertThatThrownBy(() -> emailVerificationService.assertVerified("test@test.com"))
                .isInstanceOf(EmailVerificationException.class)
                .hasMessageContaining("인증이 완료되지 않았습니다");
    }
}
