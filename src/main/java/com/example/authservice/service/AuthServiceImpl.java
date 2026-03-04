package com.example.authservice.service;

import com.example.authservice.dto.request.LoginRequest;
import com.example.authservice.dto.request.RefreshTokenRequest;
import com.example.authservice.dto.request.RegisterRequest;
import com.example.authservice.dto.response.AuthResponse;
import com.example.authservice.entity.Role;
import com.example.authservice.entity.User;
import com.example.authservice.exception.AlreadyUserExistsException;
import com.example.authservice.exception.InvalidCredentialException;
import com.example.authservice.exception.UserNotFoundException;
import com.example.authservice.repository.UserRepository;
import com.example.authservice.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${jwt.access-token.expiration:900000}")
    private long accessTokenExpirationMs;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) throws AlreadyUserExistsException {
        if(userRepository.findByEmail(request.getEmail()).isPresent()){
            throw new AlreadyUserExistsException("User already exists !");
        }

        if(!request.getPassword().equals(request.getConfirmPassword())){
            throw new IllegalArgumentException("Passwords do not match!");
        }
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        User saved =  userRepository.save(user);

        return buildAuthResponse(saved);
    }

    @Override
    public AuthResponse login(LoginRequest request){
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow( () -> new UserNotFoundException("User not found!"));

        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new InvalidCredentialException("Passwords do not match!");
        }

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse refreshAccessToken(RefreshTokenRequest request){
        String refreshToken = request.getRefreshToken();

        String username;
        try{
            username = jwtService.extractUsername(refreshToken);
        }catch (Exception e){
            throw new InvalidCredentialException("Invalid refresh token!");
        }

        User user = userRepository.findByEmail(username).orElseThrow( () -> new UserNotFoundException("User not found!"));

        if(!jwtService.isTokenValid(refreshToken, user)){
            throw new InvalidCredentialException("Invalid refresh token!");
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user){
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(accessTokenExpirationMs / 1000)
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
