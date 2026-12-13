
package com.example.partner_service.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.partner_service.Dto.PartnerDetailsResponse;
import com.example.partner_service.Service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminPartnerController {

    private final AdminService adminService;

    @GetMapping("/allpartner")
    public ResponseEntity<List<PartnerDetailsResponse>> allPartners(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search) {

        List<PartnerDetailsResponse> partners =
                adminService.getAllPartners(
                        pageNo, pageSize, sortBy, sortDir, search);

        return ResponseEntity.ok(partners);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Boolean> deletePartner(@PathVariable int id) {

        boolean status = adminService.delete(id);

        return ResponseEntity.ok(status);
    }
}
