package com.opdlive.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.opdlive.entity.Token;
import com.opdlive.enums.TokenStatus;

public interface TokenRepository extends JpaRepository<Token, Long> {

    // A patient's token history, newest first
    List<Token> findByPatientIdOrderByVisitDateDescCreatedAtDesc(Long patientId);

    // Queue of one service on one date, in token order
    List<Token> findByVisitDateAndClinicServiceIdOrderByTokenNumberAsc(LocalDate visitDate, Long clinicServiceId);

    // All tokens of one date, in booking order
    List<Token> findByVisitDateOrderByCreatedAtAsc(LocalDate visitDate);

    // Used to stop a patient from having 2 active tokens on the same date
    boolean existsByPatientIdAndVisitDateAndStatusIn(Long patientId, LocalDate visitDate,
            Collection<TokenStatus> statuses);

    // Highest token number for a service on a date (returns null if there is no token yet)
    @Query("SELECT MAX(t.tokenNumber) FROM Token t "
            + "WHERE t.visitDate = :visitDate AND t.clinicService.id = :serviceId")
    Integer findMaximumTokenNumber(@Param("visitDate") LocalDate visitDate,
            @Param("serviceId") Long serviceId);
}
