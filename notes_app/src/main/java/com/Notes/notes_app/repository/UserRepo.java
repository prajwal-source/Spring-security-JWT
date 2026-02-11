package com.Notes.notes_app.repository;


import com.Notes.notes_app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepo extends JpaRepository<User,Integer> {
    UserDetails findByUsername(String username);
}
