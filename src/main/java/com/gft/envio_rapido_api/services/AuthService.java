package com.gft.envio_rapido_api.services;

import com.gft.envio_rapido_api.dto.requests.LoginRequestDto;
import com.gft.envio_rapido_api.exceptions.UnauthorizedException;
import com.gft.envio_rapido_api.repositories.UserRepository;
import com.gft.envio_rapido_api.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String authenticate(LoginRequestDto loginRequestDto){
        Optional<String> tokenOptional = userRepository.findByEmail(loginRequestDto.email())
                .filter(u -> passwordEncoder.matches(loginRequestDto.password(), u.getPassword()))
                .map(u -> jwtUtil.generateToken(u.getId().toString(), u.getRole()));
        if(tokenOptional.isEmpty()){
            throw new UnauthorizedException("Email ou senha incorreto");
        }
        System.out.println("Token gerado: " + tokenOptional.get());
        return tokenOptional.get();
    }
}
