package com.inmobile.test.services;

import com.inmobile.test.client.GoogleTokenClient;
import com.inmobile.test.client.GoogleUserInfoClient;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.dtos.responses.TokenPayload;
import com.inmobile.test.models.RefreshToken;
import com.inmobile.test.models.User;
import com.inmobile.test.repositories.RefreshTokenRepository;
import com.inmobile.test.repositories.UserRepository;
import io.micrometer.common.util.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "AUTHENTICATION-SERVICE")
public class AuthenticationService {

    @Value("${google.client-id}")
    private String CLIENT_ID_GOOGLE;

    @Value("${google.secret-key}")
    private String SECRET_KEY_GOOGLE;

    @Value("${google.redirect-uri}")
    private String REDIRECT_URI_GOOGLE;

    private static final String GRANT_TYPE = "authorization_code";

    private final GoogleTokenClient googleTokenClient;
    private final GoogleUserInfoClient googleUserInfoClient;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse loginGoogle(String code) throws Exception{
        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("code", code);
        formData.add("client_id", CLIENT_ID_GOOGLE);
        formData.add("client_secret", SECRET_KEY_GOOGLE);
        formData.add("redirect_uri", REDIRECT_URI_GOOGLE);
        formData.add("grant_type", GRANT_TYPE);

        var exchangeToken = googleTokenClient.exchangeToken(formData);

        var userProfiles = googleUserInfoClient.getUserInfo("Bearer " + exchangeToken.getAccessToken());

        var email = userProfiles.getEmail();

        var name = userProfiles.getName();
        if(StringUtils.isBlank(name)) {
            var givenName = userProfiles.getGivenName();
            var familyName = userProfiles.getFamilyName();
            name = Stream.of(familyName, givenName)
                    .filter(Objects::nonNull)
                    .filter(StringUtils::isNotBlank)
                    .map(String::trim)
                    .collect(Collectors.joining(" "));
        }

        if(StringUtils.isBlank(name)) {
            name = email.split("@")[0];
        }
        var username = name;

        var user = userRepository.findByEmail(email)
                .orElseGet(() -> onboardUser(email, username, userProfiles.getPicture()));

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        TokenPayload refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());

        RefreshToken refreshToken1 = new RefreshToken();
        refreshToken1.setUser(user);
        refreshToken1.setRefreshToken(refreshToken.getToken());
        refreshToken1.setExpiryDate(refreshToken.getExpiredTime());

        refreshTokenRepository.deleteByUserId(user.getId());
        refreshTokenRepository.save(refreshToken1);

        return new LoginResponse(accessToken, refreshToken.getToken(), user.getEmail());
    }

    private User onboardUser(String email, String username, String avatar) {
        if(email == null || email.isEmpty()) {
            String uuid = UUID.randomUUID().toString();
            email = username + "_" + uuid + "@gmail.com";
        }
        User user = new User();
        user.setEmail(email);
        user.setTurns(5);
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user = userRepository.save(user);
        return user;
    }
}
