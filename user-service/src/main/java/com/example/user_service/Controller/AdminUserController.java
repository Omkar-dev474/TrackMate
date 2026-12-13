
package com.example.user_service.Controller;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_service.Service.AdminUserService;
import com.example.user_service.dto.ResponseUserDto;
import com.example.user_service.exception.ResourceNotFoundException;
import com.example.user_service.exception.BadRequestException;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    // Show all users with pagination and search
    @GetMapping("/showAllUsers")
    public ResponseEntity<Page<ResponseUserDto>> showAllUsers(
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize,
            @RequestParam(required = false, defaultValue = "userProfileId") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search) {

        if (pageNo < 1) {
            throw new BadRequestException(
                    "Page number must be greater than or equal to 1");
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new BadRequestException(
                    "Page size must be between 1 and 100");
        }
        if (!sortDir.equalsIgnoreCase("asc")
                && !sortDir.equalsIgnoreCase("desc")) {

            throw new BadRequestException(
                    "Sort direction must be asc or desc");
        }
        Page<ResponseUserDto> users = adminUserService.showAllUsers(
                pageNo, pageSize, sortBy, sortDir, search);

        return ResponseEntity.ok(users);
    }

    // Delete user by profile ID
    @DeleteMapping("/deleteUser/{userProfileId}")
    public ResponseEntity<String> deleteUserById(
            @PathVariable String userProfileId) {

        boolean status = adminUserService.deleteById(userProfileId);

        if (!status) {
            throw new ResourceNotFoundException(
                    "User not found with profile ID: " + userProfileId);
        }

        return ResponseEntity.ok("User deleted successfully");
    }
}
