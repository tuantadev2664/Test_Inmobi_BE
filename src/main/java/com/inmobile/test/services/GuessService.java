package com.inmobile.test.services;

import com.inmobile.test.dtos.requests.GuessRequest;
import com.inmobile.test.dtos.responses.GuessResponse;
import com.inmobile.test.mapper.UserMapper;
import com.inmobile.test.models.User;
import com.inmobile.test.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j(topic = "GUESS-SERVICE")
@RequiredArgsConstructor
public class GuessService {

    private final UserRepository userRepository;
    private final RedisTemplate<String, String> redisTemplate;
    @Autowired
    private ObjectMapper objectMapper;
    private final UserMapper userMapper;

    @Transactional
    public GuessResponse guess(GuessRequest request, Long userId){

        User user = userRepository.findByIdForUpdate(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getTurns() <= 0){
            throw new RuntimeException("No turns left");
        }

        user.setTurns(user.getTurns() - 1);

        double winChance = ThreadLocalRandom.current().nextDouble(0, 1);

        int systemNumber;
        boolean win;

        if (winChance < 0.25){
            systemNumber = ThreadLocalRandom.current().nextInt(1, 6);
            win = request.getUserNumber() == systemNumber;
        } else {
            do {
                systemNumber = ThreadLocalRandom.current().nextInt(1, 6);
            } while (request.getUserNumber() == systemNumber);

            win = false;
        }

        log.info("User {} guessed {}, system number is {}, winChance {}", user.getEmail(), request.getUserNumber(), systemNumber, winChance);

        if (win) {
            user.setScore(user.getScore() + 1);
        }

        userRepository.save(user);

        redisTemplate.opsForZSet().add("game:leaderboard", user.getEmail(), (int) user.getScore());

        String cacheKey = "user:profile:" + userId;

        try {
            log.info("cache update for: " + user.getEmail());
            String jsonToCache = objectMapper.writeValueAsString(userMapper.toUserDTO(user));
            
            // Save to Redis with an expiration time of 10 minutes
            redisTemplate.opsForValue().set(cacheKey, jsonToCache, Duration.ofMinutes(10));
        } catch (JacksonException e) {
            log.error("Error writing cache for user " + userId, e);
        }

        return new GuessResponse(systemNumber, win, request.getUserNumber());
    }
}
