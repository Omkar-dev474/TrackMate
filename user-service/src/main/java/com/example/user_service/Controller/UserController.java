
package com.example.user_service.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_service.Service.UserService;
import com.example.user_service.dto.RequestUpdateDto;
import com.example.user_service.dto.RequestUserDto;
import com.example.user_service.dto.ResponseUpdateDto;
import com.example.user_service.dto.ResponseUserDto;
import com.example.user_service.exception.ResourceNotFoundException;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Get user by email
    @GetMapping("/get")
    public ResponseEntity<ResponseUserDto> getUser(
            @RequestHeader("X-USER-EMAIL") String email) {

        ResponseUserDto response = userService.getUserByEmail(email);

        if (response == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        return ResponseEntity.ok(response);
    }

    // Check whether user exists
    @GetMapping("/{keycloakUserid}/exists")
    public ResponseEntity<Boolean> checkUserExists(
            @PathVariable String keycloakUserid) {

        boolean exists = userService.checkUserExists(keycloakUserid);

        return ResponseEntity.ok(exists);
    }

    // Get user by Keycloak user ID
    @GetMapping("/{keycloakUserid}")
    public ResponseEntity<ResponseUserDto> getUserById(
            @PathVariable String keycloakUserid) {

        ResponseUserDto response = userService.getUserById(keycloakUserid);

        if (response == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + keycloakUserid);
        }

        return ResponseEntity.ok(response);
    }
    
    // Register user
    @PostMapping("/register")
    public ResponseEntity<ResponseUserDto> registerUser(
            @Valid @RequestBody RequestUserDto requestUserDto) {

        ResponseUserDto response = userService.registerUser(requestUserDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update user
    @PutMapping("/update")
    public ResponseEntity<ResponseUpdateDto> updateUser(
            @Valid @RequestBody RequestUpdateDto requestUpdateDto,
            @RequestHeader("X-USER-EMAIL") String email) {

        ResponseUpdateDto response =
                userService.UpdateData(requestUpdateDto, email);

        if (response == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        return ResponseEntity.ok(response);
    }

    // Delete user
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteUser(
            @RequestHeader("X-USER-EMAIL") String email) {

        boolean isDeleted = userService.deleteUser(email);

        if (!isDeleted) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        return ResponseEntity.ok("User deleted successfully");
    }
}
