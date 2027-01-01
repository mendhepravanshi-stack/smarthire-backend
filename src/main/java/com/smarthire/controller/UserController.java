
package com.smarthire.controller;

import com.smarthire.entity.User;
import com.smarthire.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@RequestBody User user) {

        userService.registerUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("message", "Registration successful!"));
    }
  @PostMapping("/login")
public ResponseEntity<Map<String, String>> loginUser(
        @RequestBody User user,
        HttpServletRequest request) {

    User loggedInUser = userService.loginUser(
            user.getEmail(),
            user.getPassword()
    );

    // Regenerate session ID after successful login
    HttpSession session = request.getSession(true);
    request.changeSessionId();

    session.setAttribute("userId", loggedInUser.getId());
    session.setAttribute("role", loggedInUser.getRole());
    session.setAttribute("fullName", loggedInUser.getFullName());

    return ResponseEntity.ok(Map.of(
            "message", "Login successful!",
            "role", loggedInUser.getRole()
    ));
}

  @GetMapping("/count")
public ResponseEntity<?> getTotalUsers(HttpSession session) {

    String role = (String) session.getAttribute("role");

    if (role == null || !role.equalsIgnoreCase("admin")) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required!"));
    }

    return ResponseEntity.ok(userService.getTotalUsers());
}
@GetMapping
public ResponseEntity<?> getAllUsers(HttpSession session) {

    String role = (String) session.getAttribute("role");

    if (role == null || !role.equalsIgnoreCase("admin")) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Admin access required!"));
    }

    List<Map<String, Object>> users = userService.getAllUsers()
            .stream()
            .map(user -> Map.<String, Object>of(
                    "id", user.getId(),
                    "fullName", user.getFullName(),
                    "email", user.getEmail(),
                    "role", user.getRole()
            ))
            .collect(Collectors.toList());

    return ResponseEntity.ok(users);
}


@GetMapping("/session")
public ResponseEntity<Map<String, Object>> checkSession(
        HttpSession session) {

    Long userId = (Long) session.getAttribute("userId");
    String role = (String) session.getAttribute("role");
    String fullName = (String) session.getAttribute("fullName");

    if (userId == null || role == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Not logged in!"));
    }

    return ResponseEntity.ok(Map.of(
            "userId", userId,
            "role", role,
            "name", fullName != null ? fullName : "Candidate"
    ));
}


@PostMapping("/logout")
public ResponseEntity<Map<String, String>> logoutUser(
        HttpSession session) {

    session.invalidate();

    return ResponseEntity.ok(
            Map.of("message", "Logout successful!")
    );
}
}

