package com.auth.controller;


import com.auth.exception.BadRequestException;
import com.auth.model.dto.JwtTokenResponse;
import com.auth.model.dto.LoginRequest;
import com.auth.model.dto.UserDto;
import com.auth.model.entity.User;
import com.auth.service.MyUserDetails;
import com.auth.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public UserController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/get-all")
    public ResponseEntity<List<UserDto>> getAll(){
        List<UserDto> users=userService.getAll();
        return new ResponseEntity<>(users,HttpStatus.OK);
    }
    @PostMapping("/register-user")
    public ResponseEntity<UserDto> registerUser(@RequestBody User user){
        UserDto userDto=userService.saveUser(user);
        return new ResponseEntity<>(userDto, HttpStatus.CREATED);
    }

    @PostMapping("/generate-token")
    public ResponseEntity<JwtTokenResponse> generateToken(@RequestBody LoginRequest loginRequest){
        try{
            Authentication authentication=authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),
                            loginRequest.getPassword())
            );
             MyUserDetails myUserDetails =(MyUserDetails) authentication.getPrincipal();
            User user=myUserDetails.user();
             JwtTokenResponse jwtTokenResponse =userService.generateToken(user);
            return new ResponseEntity<>(jwtTokenResponse,HttpStatus.OK);
        } catch (AuthenticationException e) {
            throw new BadRequestException("Invalid Credentials");
        }

    }
}
