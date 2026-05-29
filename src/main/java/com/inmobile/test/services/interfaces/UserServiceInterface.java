package com.inmobile.test.services.interfaces;

import com.inmobile.test.dtos.LeaderboardEntryDTO;
import com.inmobile.test.dtos.UserDTO;
import com.inmobile.test.dtos.requests.CreateUserRequest;
import com.inmobile.test.dtos.requests.LoginRequest;
import com.inmobile.test.dtos.requests.RefreshTokenRequest;
import com.inmobile.test.dtos.responses.CreateUserResponse;
import com.inmobile.test.dtos.responses.LoginResponse;
import com.inmobile.test.dtos.responses.TokenResponse;

import java.util.List;

public interface UserServiceInterface {
    LoginResponse login(LoginRequest request);
    CreateUserResponse register(CreateUserRequest request) throws Exception;
    UserDTO me(Long id) throws Exception;
    TokenResponse refresh(RefreshTokenRequest request) throws Exception;
    List<LeaderboardEntryDTO> leaderboard() throws Exception;
}
