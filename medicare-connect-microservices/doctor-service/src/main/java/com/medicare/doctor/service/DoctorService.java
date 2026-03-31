package com.medicare.doctor.service;

import com.medicare.doctor.client.AuthClient;
import com.medicare.doctor.dto.*;
import com.medicare.doctor.model.AvailabilitySlot;
import com.medicare.doctor.model.DoctorProfile;
import com.medicare.doctor.repository.AvailabilitySlotRepository;
import com.medicare.doctor.repository.DoctorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorProfileRepository doctorProfileRepository;
    private final AvailabilitySlotRepository availabilitySlotRepository;
    private final AuthClient authClient;

    public List<DoctorResponse> searchDoctors(String query) {
        List<DoctorProfile> profiles = (query == null || query.isBlank())
                ? doctorProfileRepository.findAll()
                : doctorProfileRepository.findBySpecializationContainingIgnoreCaseOrDepartmentContainingIgnoreCase(query, query);
        return profiles.stream().map(this::toResponse).toList();
    }

    public DoctorResponse upsertProfile(Long userId, DoctorProfileRequest request) {
        DoctorProfile profile = doctorProfileRepository.findByUserId(userId)
                .orElse(DoctorProfile.builder().userId(userId).build());
        profile.setSpecialization(request.specialization());
        profile.setDepartment(request.department());
        profile.setExperienceYears(request.experienceYears());
        profile.setQualification(request.qualification());
        profile.setBio(request.bio());
        profile.setConsultationFee(request.consultationFee());
        profile.setHospitalName(request.hospitalName());
        return toResponse(doctorProfileRepository.save(profile));
    }

    public AvailabilityResponse addSlot(Long userId, AvailabilityRequest request) {
        DoctorProfile profile = doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Create doctor profile first"));
        AvailabilitySlot saved = availabilitySlotRepository.save(AvailabilitySlot.builder()
                .doctorProfileId(profile.getId())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .available(true)
                .build());
        return new AvailabilityResponse(saved.getId(), saved.getStartTime(), saved.getEndTime(), saved.isAvailable());
    }

    public List<AvailabilityResponse> getSlots(Long doctorProfileId) {
        return availabilitySlotRepository.findByDoctorProfileIdAndAvailableTrueOrderByStartTimeAsc(doctorProfileId)
                .stream()
                .map(slot -> new AvailabilityResponse(slot.getId(), slot.getStartTime(), slot.getEndTime(), slot.isAvailable()))
                .toList();
    }

    public InternalSlotResponse getInternalSlot(Long slotId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot not found"));
        return new InternalSlotResponse(slot.getId(), slot.getDoctorProfileId(), slot.getStartTime(), slot.getEndTime(), slot.isAvailable());
    }

    public DoctorResponse getDoctorProfile(Long profileId) {
        DoctorProfile profile = doctorProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor profile not found"));
        return toResponse(profile);
    }

    public void markSlotUnavailable(Long slotId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot not found"));
        slot.setAvailable(false);
        availabilitySlotRepository.save(slot);
    }

    public void markSlotAvailable(Long slotId) {
        AvailabilitySlot slot = availabilitySlotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Slot not found"));
        slot.setAvailable(true);
        availabilitySlotRepository.save(slot);
    }

    public DoctorResponse getDoctorProfileByUserId(Long userId) {
        DoctorProfile profile = doctorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor profile not found"));
        return toResponse(profile);
    }

    public long countProfiles() {
        return doctorProfileRepository.count();
    }

    private DoctorResponse toResponse(DoctorProfile profile) {
        AuthUserResponse user = authClient.getUserById(profile.getUserId());
        return new DoctorResponse(profile.getId(), profile.getUserId(), user.fullName(), user.email(), profile.getSpecialization(),
                profile.getDepartment(), profile.getExperienceYears(), profile.getQualification(), profile.getBio(),
                profile.getConsultationFee(), profile.getHospitalName());
    }
}
