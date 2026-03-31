package com.medicare.doctor.repository;

import com.medicare.doctor.model.AvailabilitySlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {
    List<AvailabilitySlot> findByDoctorProfileIdAndAvailableTrueOrderByStartTimeAsc(Long doctorProfileId);
}
