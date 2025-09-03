package com.group1.capstone.controller;

import java.util.List;
import java.util.stream.Collectors;

import com.group1.capstone.model.dto.UserRequestDto;
import com.group1.capstone.model.mapper.UserRequestMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.group1.capstone.model.entity.User;
import com.group1.capstone.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/user")
@Tag(name = "User", description = "User management operations")
public class UserController {

    private final UserService userService;
    private final UserRequestMapper userRequestMapper;

    public UserController(UserService userService, UserRequestMapper userRequestMapper) {
        this.userService = userService;
        this.userRequestMapper = userRequestMapper;
    }

    // 1. Get all users
    @GetMapping
    public ResponseEntity<List<UserRequestDto>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers().stream()
                .map(userRequestMapper::toDto)
                .collect(Collectors.toList()));
    }

    // 2. Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserRequestDto> getUserById(@PathVariable int id) {
        return ResponseEntity.ok(userRequestMapper.toDto(userService.getUserById(id)));
    }

    // 2.1. Get user by Username
    @GetMapping("/username/{username}")
    public ResponseEntity<UserRequestDto> getUserByUsername(@PathVariable String username) {
        return ResponseEntity.ok(userRequestMapper.toDto(userService.getUserByUsername(username)));
    }

    // 3. Get user count
    @GetMapping("/count")
    public ResponseEntity<Long> getUserCount() {
        return ResponseEntity.ok(userService.getUserCount());
    }

    // 4. Add new user
    @PostMapping
    public ResponseEntity<User> addUser(@RequestBody User user) {
        return ResponseEntity.ok(userService.addUser(user));
    }

    // 5. Update user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable int id, @RequestBody User updatedUser) {
        return ResponseEntity.ok(userService.updateUser(id, updatedUser));
    }

    // 6. Delete user
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build(); // HTTP 204 No Content
    }
}