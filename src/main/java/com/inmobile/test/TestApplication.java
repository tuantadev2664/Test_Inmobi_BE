package com.inmobile.test;

import com.inmobile.test.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.RedisTemplate;

@Slf4j(topic = "TEST-APPLICATION")
@SpringBootApplication
@RequiredArgsConstructor
public class TestApplication {

	public static void main(String[] args) {
		SpringApplication.run(TestApplication.class, args);
	}

	@Bean
	ApplicationRunner warmUpLeaderboardCache(UserRepository userRepository, RedisTemplate<String, String> redisTemplate){
		log.info("Warming up leaderboard cache...");
		return args -> {
			String cacheKey = "game:leaderboard";
			redisTemplate.delete(cacheKey);
			userRepository.findTop10ByOrderByScoreDesc().forEach(user -> redisTemplate.opsForZSet().add(cacheKey, user.getEmail(), user.getScore()));
		};
	}
}
