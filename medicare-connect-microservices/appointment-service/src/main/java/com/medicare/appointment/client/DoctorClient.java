package com.medicare.appointment.client;

import com.medicare.appointment.dto.DoctorResponse;
import com.medicare.appointment.dto.InternalSlotResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "doctor-service")
public interface DoctorClient {

    @GetMapping("/internal/doctors/slots/{slotId}")
    InternalSlotResponse getSlot(@PathVariable("slotId") Long slotId);

    @GetMapping("/internal/doctors/profiles/{profileId}")
    DoctorResponse getProfile(@PathVariable("profileId") Long profileId);

    @GetMapping("/internal/doctors/profiles/by-user/{userId}")
    DoctorResponse getProfileByUserId(@PathVariable("userId") Long userId);

    @PostMapping("/internal/doctors/slots/{slotId}/reserve")
    void reserveSlot(@PathVariable("slotId") Long slotId);

    @PostMapping("/internal/doctors/slots/{slotId}/release")
    void releaseSlot(@PathVariable("slotId") Long slotId);
}