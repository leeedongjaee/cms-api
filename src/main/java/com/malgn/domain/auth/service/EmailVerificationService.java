package com.malgn.domain.auth.service;

import com.malgn.common.exception.DuplicateException;
import com.malgn.common.exception.EmailVerificationException;
import com.malgn.domain.user.entity.EmailVerification;
import com.malgn.domain.user.repository.EmailVerificationRepository;
import com.malgn.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${email.verification.expiration-minutes}")
    private int expirationMinutes;

    @Value("${email.verification.code-length}")
    private int codeLength;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Transactional
    public void sendCode(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateException("이미 가입된 이메일입니다: " + email);
        }
        verificationRepository.deleteAllPendingByEmail(email);

        String code = generateCode();
        verificationRepository.save(EmailVerification.builder()
                .email(email)
                .code(code)
                .expiresAt(LocalDateTime.now().plusMinutes(expirationMinutes))
                .build());

        emailService.sendVerificationCode(email, code, expirationMinutes);
        log.info("인증번호 발급: {}", email);
    }

    @Transactional
    public void verifyCode(String email, String code) {
        EmailVerification verification = verificationRepository
                .findTopByEmailAndVerifiedFalseOrderByCreatedAtDesc(email)
                .orElseThrow(() -> new EmailVerificationException(
                        "발급된 인증번호가 없습니다. 인증번호 발송을 먼저 요청해 주세요."));

        if (verification.isExpired()) {
            throw new EmailVerificationException("인증번호가 만료되었습니다. 다시 요청해 주세요.");
        }
        if (!verification.getCode().equals(code)) {
            throw new EmailVerificationException("인증번호가 올바르지 않습니다.");
        }

        verification.markVerified();
        log.info("이메일 인증 완료: {}", email);
    }


    @Transactional(readOnly = true)
    public void assertVerified(String email) {
        if (!verificationRepository.existsVerifiedByEmail(email)) {
            throw new EmailVerificationException(
                    "이메일 인증이 완료되지 않았습니다. 인증 후 회원가입을 진행해 주세요.");
        }
    }

    private String generateCode() {
        int bound = (int) Math.pow(10, codeLength);
        return String.format("%0" + codeLength + "d", SECURE_RANDOM.nextInt(bound));
    }

    //1시간마다 인증 코드 초기화
    @Scheduled(fixedRate = 3_600_000)
    @Transactional
    public void cleanupExpiredCodes() {
        verificationRepository.deleteAllExpired(LocalDateTime.now());
        log.debug("만료된 인증 코드 정리 완료");
    }
}
