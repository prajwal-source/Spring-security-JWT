package com.Notes.notes_app.controller;

import com.Notes.notes_app.dto.LoginRequest;
import com.Notes.notes_app.dto.LoginResponse;
import com.Notes.notes_app.dto.RegisterRequest;
import com.Notes.notes_app.dto.UserResponse;
import com.Notes.notes_app.security.jwt.JwtUtils;
import com.Notes.notes_app.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {
    @Autowired
    public PasswordEncoder encoder;
    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private AuthenticationManager manager;

    @PostMapping("/public/register")
    public ResponseEntity<UserResponse>registerUser(@RequestBody RegisterRequest request){
        String encryptedPass= encoder.encode(request.getPassword());
        request.setPassword(encryptedPass);
        request.setRole("ROLE_USER");
        return userService.registerUser(request);
    }
    @GetMapping("/user")
    public ResponseEntity<List<UserResponse>> getUsers(){
        return userService.findAllUsers();
    }
    @PostMapping("/public/login")

    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request,
                                                    HttpServletRequest httpRequest){
        UsernamePasswordAuthenticationToken token=
                new UsernamePasswordAuthenticationToken(request.getUsername(),request.getPassword());
        Authentication authentication =manager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails=(UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        String jwtToken= jwtUtils.generateTokenFromUsername(userDetails);
        LoginResponse loginResponse= new LoginResponse(userDetails.getUsername(),jwtToken);
        return ResponseEntity.ok(loginResponse);
    }

    @GetMapping("/message")
    public String message(){
        return "This is Testing message";
    }
}
