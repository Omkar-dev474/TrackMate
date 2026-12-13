
package com.example.partner_service.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.partner_service.Dto.DeliveryAgentResponse;
import com.example.partner_service.Dto.PartnerDetailsResponse;
import com.example.partner_service.Dto.VehicleResponse;
import com.example.partner_service.exception.BadRequestException;
import com.example.partner_service.exception.ResourceNotFoundException;
import com.example.partner_service.Model.Partner;
import com.example.partner_service.Repository.DeliverAgentRepository;
import com.example.partner_service.Repository.PartnerRepository;
import com.example.partner_service.Repository.VechicleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final PartnerRepository pRepo;
    private final DeliverAgentRepository dRepo;
    private final VechicleRepository vRepo;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "companyName",
            "contactPerson",
            "email",
            "phone",
            "status"
    );

    public List<PartnerDetailsResponse> getAllPartners(
            int pageNo,
            int pageSize,
            String sortBy,
            String sortDir,
            String search) {

        // Validate pagination
        if (pageNo < 1) {
            throw new BadRequestException("Page number must be at least 1");
        }

        if (pageSize < 1 || pageSize > 100) {
            throw new BadRequestException("Page size must be between 1 and 100");
        }

        // Validate sorting field
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Invalid sort field: " + sortBy);
        }

        // Validate sorting direction
        if (sortDir == null ||
                (!sortDir.equalsIgnoreCase("asc")
                && !sortDir.equalsIgnoreCase("desc"))) {
            throw new BadRequestException("Sort direction must be asc or desc");
        }

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PageRequest pageable = PageRequest.of(pageNo - 1, pageSize, sort);

        Page<Partner> partnerPage;

        if (search != null && !search.isBlank()) {
            partnerPage = pRepo.searchPartners(search.trim(), pageable);
        } else {
            partnerPage = pRepo.findAll(pageable);
        }

        return partnerPage.getContent()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private PartnerDetailsResponse convertToDto(Partner partner) {

        List<DeliveryAgentResponse> agents =
                dRepo.findByPartnerId(partner.getId())
                        .stream()
                        .map(agent -> DeliveryAgentResponse.builder()
                                .id(agent.getId())
                                .partnerId(agent.getPartnerId())
                                .name(agent.getName())
                                .phone(agent.getPhone())
                                .vechicleNumber(agent.getVehicleNumber())
                                .status(agent.getStatus())
                                .build())
                        .collect(Collectors.toList());

        List<VehicleResponse> vehicles =
                vRepo.findByPartnerId(partner.getId())
                        .stream()
                        .map(vehicle -> VehicleResponse.builder()
                                .id(vehicle.getId())
                                .partnerId(vehicle.getPartnerId())
                                .vehicleNumber(vehicle.getVehicleNumber())
                                .vehicleType(vehicle.getVehicleType())
                                .capacity(vehicle.getCapacity())
                                .registrationNumber(vehicle.getRegistrationNumber())
                                .insuranceNumber(vehicle.getInsuranceNumber())
                                .status(vehicle.getStatus())
                                .build())
                        .collect(Collectors.toList());

        return PartnerDetailsResponse.builder()
                .id(partner.getId())
                .companyName(partner.getCompanyName())
                .contactPerson(partner.getContactPerson())
                .email(partner.getEmail())
                .phone(partner.getPhone())
                .address(partner.getAddress())
                .status(partner.getStatus())
                .deliveryAgents(agents)
                .vehicles(vehicles)
                .build();
    }

    public Boolean delete(int id) {

        if (id <= 0) {
            throw new BadRequestException("Invalid partner ID");
        }

        Partner partner = pRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Partner not found with ID: " + id));

        // Delete child records first
        if (dRepo.existsByPartnerId(id)) {
            dRepo.deleteByPartnerId(id);
        }

        if (vRepo.existsByPartnerId(id)) {
            vRepo.deleteByPartnerId(id);
        }

        // Delete parent record after children
        pRepo.delete(partner);

        log.info("Partner deleted successfully. Partner ID: {}", id);

        return true;
    }
}
