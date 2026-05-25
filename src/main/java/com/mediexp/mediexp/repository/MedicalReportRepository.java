package com.mediexp.mediexp.repository;

import com.mediexp.mediexp.domain.AppUser;
import com.mediexp.mediexp.domain.MedicalReport;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalReportRepository extends JpaRepository<MedicalReport, Long> {

    List<MedicalReport> findByUserOrderByCreatedAtDesc(AppUser user);

    Optional<MedicalReport> findByIdAndUser(Long id, AppUser user);

    boolean existsByUserAndTitle(AppUser user, String title);
}
