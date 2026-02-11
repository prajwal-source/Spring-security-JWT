package com.Notes.notes_app.service;

import com.Notes.notes_app.dto.LoginRequest;
import com.Notes.notes_app.dto.LoginResponse;
import com.Notes.notes_app.dto.RegisterRequest;
import com.Notes.notes_app.dto.UserResponse;
import com.Notes.notes_app.model.User;
import com.Notes.notes_app.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
public class UserService {
    @Autowired
    public UserRepo repo;
    public ResponseEntity<UserResponse> registerUser(RegisterRequest request) {
        UserResponse response= new UserResponse();
        response.setUsername(request.getUsername());
        response.setEmail(request.getEmail());
        User user=new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        repo.save(user);
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<List<UserResponse>> findAllUsers() {
        List<User> userList=repo.findAll();
        List<UserResponse>result=new ArrayList<>();
        for(User user:userList){
            UserResponse response=new UserResponse();
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            result.add(response);
        }
        return ResponseEntity.ok(result);
    }


}
