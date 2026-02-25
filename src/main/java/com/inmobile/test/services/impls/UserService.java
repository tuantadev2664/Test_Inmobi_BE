package com.inmobile.test.services.impls;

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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements UserServiceInterface {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;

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

            return userMapper.toUserResponse(user);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserDTO me(Long id) throws Exception {

        User user = userRepository.findById(id).orElseThrow(() -> new Exception("User Not Found"));
        return userMapper.toUserDTO(user);
    }

    @Override
    public List<UserDTO> leaderboard() {

        List<UserDTO> list = userRepository.findTop10ByOrderByScoreDesc().stream().map(userMapper::toUserDTO).toList();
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
