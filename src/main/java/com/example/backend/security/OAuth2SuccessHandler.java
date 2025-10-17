package com.example.backend.security;

import com.example.backend.dto.AuthResponse;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Value("${frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String username = oAuth2User.getAttribute("login");

        if (email == null) {
            log.warn("OAuth2 user email is null. Using username as email fallback.");
            email = username + "@github.oauth.user";
        }

        log.info("OAuth2 User Authenticated: email={}, username={}", email, username);


        String finalEmail = email;
        User user = userRepository.findByUsername(username)
                .map(existingUser -> {

                    log.info("Existing OAuth2 user found: {}", existingUser.getUsername());

                    return existingUser;
                })
                .orElseGet(() -> {
                    log.info("New OAuth2 user. Registering: {}", username);
                    User newUser = User.builder()
                            .email(finalEmail)
                            .username(username)
                            .password(null)
                            .build();
                    return userRepository.save(newUser);
                });

        String accessToken = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();

        log.info("Generated JWT for user: {}", user.getUsername());

        String targetUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/oauth/redirect")
                .queryParam("accessToken", authResponse.getAccessToken())
                .queryParam("refreshToken", authResponse.getRefreshToken())
                .build()
                .encode(StandardCharsets.UTF_8)
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
