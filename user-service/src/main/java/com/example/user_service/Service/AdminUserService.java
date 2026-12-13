
package com.example.user_service.Service;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.user_service.Model.User_Profile;
import com.example.user_service.Repository.User_ProfileRepo;
import com.example.user_service.dto.ResponseUserDto;
import com.example.user_service.exception.BadRequestException;
import com.example.user_service.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminUserService {

    private final User_ProfileRepo user_ProfileRepo;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "userProfileId",
            "firstName",
            "lastName",
            "email",
            "phoneNumber",
            "dateOfBirth"
    );

    // Show all users with pagination, sorting and search
    public Page<ResponseUserDto> showAllUsers(
            int pageNo,
            int pageSize,
            String sortBy,
            String sortDir,
            String search) {

        // Validate page number
        if (pageNo < 1) {
            throw new BadRequestException(
                    "Page number must be greater than or equal to 1");
        }

        // Validate page size
        if (pageSize < 1 || pageSize > 100) {
            throw new BadRequestException(
                    "Page size must be between 1 and 100");
        }

        // Validate sort field
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException(
                    "Invalid sort field: " + sortBy);
        }

        // Validate sort direction
        if (!sortDir.equalsIgnoreCase("asc")
                && !sortDir.equalsIgnoreCase("desc")) {

            throw new BadRequestException(
                    "Sort direction must be asc or desc");
        }

        // Create sorting
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        // Create pagination
        PageRequest pageable = PageRequest.of(
                pageNo - 1,
                pageSize,
                sort
        );

        Page<User_Profile> users;

        // Search users
        if (search != null && !search.isBlank()) {

            users = user_ProfileRepo
                    .findByFirstNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                            search.trim(),
                            search.trim(),
                            pageable
                    );

        } else {

            users = user_ProfileRepo.findAll(pageable);
        }

        log.info("Retrieved {} users", users.getNumberOfElements());

        return users.map(this::mapToResponseDto);
    }

    // Map Entity to Response DTO
    private ResponseUserDto mapToResponseDto(User_Profile user) {

        ResponseUserDto response = new ResponseUserDto();

        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setAddress(user.getAddress());
        response.setProfilePictureUrl(user.getProfilePictureUrl());
        response.setBio(user.getBio());
        response.setDateOfBirth(user.getDateOfBirth());
        response.setGender(user.getGender());

        return response;
    }

    // Delete user by profile ID
    public boolean deleteById(String userProfileId) {

        if (userProfileId == null || !userProfileId.matches("\\d+")) {
            throw new BadRequestException(
                    "Invalid user profile ID");
        }

        if (!user_ProfileRepo.existsByUserProfileId(userProfileId)) {
            throw new ResourceNotFoundException(
                    "User not found with profile ID: " + userProfileId);
        }

        Long id = Long.parseLong(userProfileId);

        user_ProfileRepo.deleteById(id);

        log.info("User deleted successfully with ID: {}", id);

        return true;
    }
}
