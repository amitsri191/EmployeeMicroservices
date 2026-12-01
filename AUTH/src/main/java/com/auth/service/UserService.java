package com.auth.service;

import com.auth.model.dto.JwtTokenResponse;
import com.auth.model.dto.UserDto;
import com.auth.model.entity.User;
import com.auth.repository.UserRepository;
import com.auth.util.JwtUtil;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.modelMapper = modelMapper;
    }
    public UserDto saveUser(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saveduser=userRepository.save(user);
        return new UserDto(
                saveduser.getId(),
                saveduser.getUsername(),
                saveduser.getEmail(),
                saveduser.getRoles()
        );
    }

    public JwtTokenResponse generateToken(User user){
        String token=jwtUtil.generatedToken(user.getUsername());
        JwtTokenResponse jwtTokenResponse=new JwtTokenResponse();
        jwtTokenResponse.setToken(token);
        jwtTokenResponse.setType("Bearer");
        jwtTokenResponse.setValidUntil(jwtUtil.extractExpiration(token).toString());
        return jwtTokenResponse;

    }

    public List<UserDto> getAll() {
        List<User> users=userRepository.findAll();
        return users.stream().map(user -> modelMapper.map(user,UserDto.class)).toList();
    }
}
