package com.malgn.domain.auth.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Async("emailTaskExecutor")
    public void sendVerificationCode(String toEmail, String code, int expirationMinutes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("이메일 인증번호 안내");
            helper.setText(buildHtml(code, expirationMinutes), true);
            mailSender.send(message);
            log.info("인증번호 이메일 발송 완료: {}", toEmail);
        } catch (MessagingException e) {
            log.error("이메일 발송 실패: {}, error: {}", toEmail, e.getMessage());
        }
    }

    private String buildHtml(String code, int expirationMinutes) {
        return """
                <div style="font-family:Arial,sans-serif;max-width:480px;margin:0 auto;padding:32px;
                            border:1px solid #e5e7eb;border-radius:12px;">
                    <h2 style="color:#111827;margin-bottom:8px;">이메일 인증</h2>
                    <p style="color:#6b7280;margin-bottom:24px;">
                        아래 인증번호를 입력하여 이메일 인증을 완료해 주세요.
                    </p>
                    <div style="background:#f3f4f6;border-radius:8px;padding:20px;text-align:center;margin-bottom:24px;">
                        <span style="font-size:36px;font-weight:700;letter-spacing:8px;color:#111827;">%s</span>
                    </div>
                    <p style="color:#9ca3af;font-size:14px;">
                        이 인증번호는 <strong>%d분</strong> 동안 유효합니다.
                    </p>
                    <p style="color:#9ca3af;font-size:14px;">
                        본인이 요청하지 않은 경우 이 메일을 무시하세요.
                    </p>
                    <hr style="border:none;border-top:1px solid #e5e7eb;margin:24px 0;" />
                </div>
                """.formatted(code, expirationMinutes);
    }
}
