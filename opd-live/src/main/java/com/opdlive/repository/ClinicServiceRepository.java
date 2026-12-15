package com.opdlive.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.opdlive.entity.ClinicService;

public interface ClinicServiceRepository extends JpaRepository<ClinicService, Long> {

    List<ClinicService> findByActiveTrue();

    boolean existsByServiceNameIgnoreCase(String serviceName);
}
