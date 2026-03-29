package com.malgn.domain.auth.service;

import com.malgn.common.exception.DuplicateException;
import com.malgn.configure.security.jwt.JwtUtil;
import com.malgn.domain.auth.dto.LoginRequest;
import com.malgn.domain.auth.dto.LoginResponse;
import com.malgn.domain.auth.dto.SignupRequest;
import com.malgn.domain.user.entity.User;
import com.malgn.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailVerificationService emailVerificationService;

    @Transactional
    public void signup(SignupRequest request) {
        emailVerificationService.assertVerified(request.getEmail());

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateException("이미 사용 중인 사용자명입니다: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateException("이미 가입된 이메일입니다: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.USER)
                .build();
        user.enable();
        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("USER");

        String token = jwtUtil.generateToken(request.getEmail(), role);

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .username(request.getEmail())
                .role(role)
                .build();
    }
}
