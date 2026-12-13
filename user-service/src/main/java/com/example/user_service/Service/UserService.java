
package com.example.user_service.Service;

import org.springframework.stereotype.Service;

import com.example.user_service.Model.User_Profile;
import com.example.user_service.Repository.User_ProfileRepo;
import com.example.user_service.dto.LoginDto;
import com.example.user_service.dto.RequestUpdateDto;
import com.example.user_service.dto.RequestUserDto;
import com.example.user_service.dto.ResponseUpdateDto;
import com.example.user_service.dto.ResponseUserDto;
import com.example.user_service.exception.BadRequestException;
import com.example.user_service.exception.DuplicateResourceException;
import com.example.user_service.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final User_ProfileRepo user_profileRepo;
    private final KeycloakService keycloakService;

    // Register User
    public ResponseUserDto registerUser(RequestUserDto requestUserDto) {

        // Check duplicate email
        if (user_profileRepo.existsByEmail(requestUserDto.getEmail())) {
            throw new DuplicateResourceException(
                    "Email already registered: " + requestUserDto.getEmail());
        }

        // Create user in Keycloak
        String userId = keycloakService.createUser(requestUserDto);

        if (userId == null || userId.isBlank()) {
            throw new RuntimeException("Failed to create user in Keycloak");
        }

        // Save user profile
        User_Profile userProfile = new User_Profile();

        userProfile.setKeycloakUserid(userId);
        userProfile.setFirstName(requestUserDto.getFirstName());
        userProfile.setLastName(requestUserDto.getLastName());
        userProfile.setEmail(requestUserDto.getEmail());
        userProfile.setBio(requestUserDto.getBio());
        userProfile.setDateOfBirth(requestUserDto.getDateOfBirth());
        userProfile.setPhoneNumber(requestUserDto.getPhoneNumber());
        userProfile.setAddress(requestUserDto.getAddress());
        userProfile.setGender(requestUserDto.getGender());
        userProfile.setProfilePictureUrl(requestUserDto.getProfilePictureUrl());

        User_Profile savedUser = user_profileRepo.save(userProfile);

        return mapToResponseDto(savedUser);
    }

    // Map User Entity to Response DTO
    private ResponseUserDto mapToResponseDto(User_Profile userProfile) {

        ResponseUserDto response = new ResponseUserDto();

        response.setFirstName(userProfile.getFirstName());
        response.setLastName(userProfile.getLastName());
        response.setEmail(userProfile.getEmail());
        response.setPhoneNumber(userProfile.getPhoneNumber());
        response.setAddress(userProfile.getAddress());
        response.setProfilePictureUrl(userProfile.getProfilePictureUrl());
        response.setBio(userProfile.getBio());
        response.setDateOfBirth(userProfile.getDateOfBirth());
        response.setGender(userProfile.getGender());

        return response;
    }

    // Map User Entity to Update Response DTO
    private ResponseUpdateDto mapToUpdateResponseDto(User_Profile userProfile) {

        ResponseUpdateDto response = new ResponseUpdateDto();

        response.setFirstName(userProfile.getFirstName());
        response.setLastName(userProfile.getLastName());
        response.setEmail(userProfile.getEmail());
        response.setPhoneNumber(userProfile.getPhoneNumber());
        response.setAddress(userProfile.getAddress());
        response.setProfilePictureUrl(userProfile.getProfilePictureUrl());
        response.setBio(userProfile.getBio());
        response.setDateOfBirth(userProfile.getDateOfBirth());
        response.setGender(userProfile.getGender());

        return response;
    }

    // Update User
    public ResponseUpdateDto UpdateData(
            RequestUpdateDto requestUpdateDto, String email) {

        // Find authenticated user using header email
        User_Profile userProfile = user_profileRepo.findByEmail(email);

        if (userProfile == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        // Prevent email modification
        if (requestUpdateDto.getEmail() != null
                && !userProfile.getEmail().equalsIgnoreCase(
                        requestUpdateDto.getEmail())) {

            throw new BadRequestException(
                    "Email cannot be updated");
        }

        // Update only provided fields
        if (requestUpdateDto.getFirstName() != null) {
            userProfile.setFirstName(requestUpdateDto.getFirstName());
        }

        if (requestUpdateDto.getLastName() != null) {
            userProfile.setLastName(requestUpdateDto.getLastName());
        }

        if (requestUpdateDto.getPhoneNumber() != null) {
            userProfile.setPhoneNumber(requestUpdateDto.getPhoneNumber());
        }

        if (requestUpdateDto.getAddress() != null) {
            userProfile.setAddress(requestUpdateDto.getAddress());
        }

        if (requestUpdateDto.getProfilePictureUrl() != null) {
            userProfile.setProfilePictureUrl(
                    requestUpdateDto.getProfilePictureUrl());
        }

        if (requestUpdateDto.getBio() != null) {
            userProfile.setBio(requestUpdateDto.getBio());
        }

        if (requestUpdateDto.getDateOfBirth() != null) {
            userProfile.setDateOfBirth(requestUpdateDto.getDateOfBirth());
        }

        if (requestUpdateDto.getGender() != null) {
            userProfile.setGender(requestUpdateDto.getGender());
        }

        User_Profile updatedUser = user_profileRepo.save(userProfile);

        return mapToUpdateResponseDto(updatedUser);
    }

    // Delete User
    public boolean deleteUser(String email) {

        User_Profile userProfile = user_profileRepo.findByEmail(email);

        if (userProfile == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        user_profileRepo.delete(userProfile);

        return true;
    }

    // Get User By Email
    public ResponseUserDto getUserByEmail(String email) {

        User_Profile userProfile = user_profileRepo.findByEmail(email);

        if (userProfile == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        return mapToResponseDto(userProfile);
    }

    // Check User Exists
    public boolean checkUserExists(String keycloakUserid) {

        return user_profileRepo.existsByKeycloakUserid(keycloakUserid);
    }

    // Get User By Keycloak ID
    public ResponseUserDto getUserById(String keycloakUserid) {

        User_Profile userProfile =
                user_profileRepo.findByKeycloakUserid(keycloakUserid);

        if (userProfile == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + keycloakUserid);
        }

        return mapToResponseDto(userProfile);
    }

    // Get Login Details
    public LoginDto getlogindetails(String email) {

        User_Profile user = user_profileRepo.findByEmail(email);

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with email: " + email);
        }

        LoginDto login = new LoginDto();

        login.setUserProfileId(user.getUserProfileId());
        login.setEmail(user.getEmail());
        login.setRole(user.getRole());

        return login;
    }
}
