package com.medicare.admin.client;

import com.medicare.admin.dto.DoctorProfileResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "doctor-service")
public interface DoctorClient {
    @GetMapping("/internal/doctors/profiles")
    List<DoctorProfileResponse> allProfiles();
}