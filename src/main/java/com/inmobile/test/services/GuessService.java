package com.inmobile.test.services;

import com.inmobile.test.dtos.requests.GuessRequest;
import com.inmobile.test.dtos.responses.GuessResponse;
import com.inmobile.test.models.User;
import com.inmobile.test.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j(topic = "GUESS-SERVICE")
@RequiredArgsConstructor
public class GuessService {

    private final UserRepository userRepository;

    public GuessResponse guess(GuessRequest request, Long userId){

        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getTurns() <= 0){
            throw new RuntimeException("No turns left");
        }

        user.setTurns(user.getTurns() - 1);

        int systemNumber = ThreadLocalRandom.current().nextInt(1, 6);

        log.info("User {} guessed {}, system number is {}", user.getEmail(), request.getUserNumber(), systemNumber);

        double winChance = ThreadLocalRandom.current().nextDouble(0, 1);
        boolean win = request.getUserNumber() == systemNumber && winChance < 0.05;

        log.info("User {} guessed {}, system number is {}, winChance {}", user.getEmail(), request.getUserNumber(), systemNumber, winChance);

        if (win) {
            user.setScore(user.getScore() + 1);
        }

        userRepository.save(user);

        return new GuessResponse(systemNumber, win, request.getUserNumber());
    }
}
