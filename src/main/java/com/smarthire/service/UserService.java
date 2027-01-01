
package com.smarthire.service;

import com.smarthire.entity.User;
import com.smarthire.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

   public UserService(
        UserRepository userRepository,
        BCryptPasswordEncoder passwordEncoder) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
}

    public User registerUser(User user) {

        if (user.getRole() == null ||
    (!user.getRole().equalsIgnoreCase("candidate") &&
     !user.getRole().equalsIgnoreCase("recruiter"))) {

    throw new RuntimeException(
        "Invalid role! Only Candidate or Recruiter allowed."
    );
}

user.setRole(user.getRole().toLowerCase());

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

    

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }
    public User loginUser(String email, String password) {

    User user = userRepository.findByEmail(email);

    if (user == null) {
        throw new RuntimeException("Email not registered!");
    }

    if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new RuntimeException("Incorrect password!");
    }

    return user;
}

public long getTotalUsers() {
    return userRepository.count();
}

public List<User> getAllUsers() {
    return userRepository.findAll();
}
}
