package com.inmobile.test.services.impls;

import com.inmobile.test.dtos.LeaderboardEntryDTO;
import com.inmobile.test.dtos.UserDTO;
import com.inmobile.test.dtos.requests.CreateUserRequest;
import com.inmobile.test.dtos.requests.LoginRequest;
import com.inmobile.test.dtos.requests.RefreshTokenRequest;
import com.inmobile.test.dtos.responses.CreateUserResponse;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.dtos.responses.TokenPayload;
import com.inmobile.test.dtos.responses.TokenResponse;
import com.inmobile.test.mapper.UserMapper;
import com.inmobile.test.models.RefreshToken;
import com.inmobile.test.models.User;
import com.inmobile.test.repositories.RefreshTokenRepository;
import com.inmobile.test.repositories.UserRepository;
import com.inmobile.test.services.JwtService;
import com.inmobile.test.services.interfaces.UserServiceInterface;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserServiceInterface {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final RedisTemplate<String, String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public LoginResponse login(LoginRequest request) {
        try{

            User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new BadCredentialsException("Email or Password invalid"));

            if(!passwordEncoder.matches(request.getPassword(), user.getPassword())) throw new BadCredentialsException("Email or Password invalid");

            String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
            TokenPayload refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());

            RefreshToken refreshToken1 = new RefreshToken();
            refreshToken1.setUser(user);
            refreshToken1.setRefreshToken(refreshToken.getToken());
            refreshToken1.setExpiryDate(refreshToken.getExpiredTime());

            refreshTokenRepository.deleteByUserId(user.getId());
            refreshTokenRepository.save(refreshToken1);

            return new LoginResponse(accessToken, refreshToken.getToken(), user.getEmail());
        } catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public CreateUserResponse register(CreateUserRequest request) throws Exception {
        try{
            if(userRepository.existsByEmail(request.getEmail())) throw new Exception("User already exists, please choose another email");

            User user = userMapper.toUser(request);
            user.setTurns(5);
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            userRepository.save(user);

            redisTemplate.opsForZSet().add("game:leaderboard", user.getEmail(), (int) user.getScore());

            return userMapper.toUserResponse(user);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserDTO me(Long id) throws Exception {
        String cacheKey = "user:profile:" + id;

        String cachedJson = redisTemplate.opsForValue().get(cacheKey);

        if (cachedJson != null) {
            try {
                log.info("Cache hit for user profile with ID: " + id);
                return objectMapper.readValue(cachedJson, UserDTO.class);
            } catch (JacksonException e) {
                // Log the error or handle it as needed
                throw new RuntimeException("Failed to parse cached user data", e);
            }
        }

        User user = userRepository.findById(id).orElseThrow(() -> new Exception("User Not Found"));
        
        var response = userMapper.toUserDTO(user);

        try {


            log.info("cache update for: " + user.getEmail());
            String jsonToCache = objectMapper.writeValueAsString(response);
            
            // Save to Redis with an expiration time of 10 minutes
            redisTemplate.opsForValue().set(cacheKey, jsonToCache, Duration.ofMinutes(10));
        } catch (JacksonException e) {
            log.error("Error writing cache for user " + id, e);
        }
        return response;
    }

    @Override
    public List<LeaderboardEntryDTO> leaderboard() {

        String cacheKey = "game:leaderboard";

        Set<ZSetOperations.TypedTuple<String>> topUsersFromRedis = 
            redisTemplate.opsForZSet().reverseRangeWithScores(cacheKey, 0, 9);
        
        if (topUsersFromRedis != null && !topUsersFromRedis.isEmpty()) {
            log.info("Cache hit for leaderboard");
            return topUsersFromRedis.stream().map(tuple -> {
                LeaderboardEntryDTO dto = new LeaderboardEntryDTO();
                dto.setEmail(tuple.getValue());
                dto.setScore(tuple.getScore().intValue()); 
                return dto;
            }).toList();
        }

        List<LeaderboardEntryDTO> list = userRepository.findTop10ByOrderByScoreDesc().stream().map(userMapper::toLeaderboardEntryDTO).toList();

        for (LeaderboardEntryDTO user : list) {
            redisTemplate.opsForZSet().add(cacheKey, user.getEmail(), user.getScore());
        }

        log.info("Cache updated for leaderboard");
        return list;
    }

    public boolean isHaveTurns(Long userId){
        var user = userRepository.findById(userId).orElse(null);
        if(user != null){
            return  user.getTurns() > 0;
        }
        return false;
    }

    @Override
    public TokenResponse refresh(RefreshTokenRequest request) throws Exception {
        RefreshToken savedToken = refreshTokenRepository.findByRefreshToken(request.getRefreshToken())
                .orElseThrow(() -> new Exception("Refresh token not found or already logged out"));

        if (!jwtService.isRefreshTokenValid(request.getRefreshToken())) {
            throw new Exception("Refresh token expired or invalid");
        }

        Optional<User> user = userRepository.findById(savedToken.getUser().getId());

        if (user.isEmpty()) {
            throw new Exception("Refresh token expired or invalid");
        }

        String accessToken = jwtService.generateAccessToken(user.get().getId(), user.get().getEmail());
        TokenPayload refreshToken = jwtService.generateRefreshToken(user.get().getId(), user.get().getEmail());

        RefreshToken refreshToken1 = new RefreshToken();
        refreshToken1.setUser(user.get());
        refreshToken1.setRefreshToken(refreshToken.getToken());
        refreshToken1.setExpiryDate(refreshToken.getExpiredTime());

        refreshTokenRepository.deleteByUserId(user.get().getId());
        refreshTokenRepository.save(refreshToken1);

        return new TokenResponse(accessToken, refreshToken.getToken());
    }
}
