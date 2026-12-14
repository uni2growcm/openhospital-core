/*
 * Open Hospital (www.open-hospital.org)
 * Copyright © 2006-2026 Informatici Senza Frontiere (info@informaticisenzafrontiere.org)
 *
 * Open Hospital is a free and open source software for healthcare data management.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * https://www.gnu.org/licenses/gpl-3.0-standalone.html
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.isf.maternity.service;

import org.isf.maternity.model.FPStatus;
import org.isf.maternity.model.FamilyPlanning;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FamilyPlanningIoOperationRepository extends JpaRepository<FamilyPlanning, Integer> {

    List<FamilyPlanning> findByPatient_CodeOrderByRegistrationDateDesc(Integer patientCode);

    Optional<FamilyPlanning> findTopByPatient_CodeAndStatusOrderByRegistrationDateDesc(Integer patientCode, FPStatus status);

    boolean existsByPatient_CodeAndStatus(Integer patientCode, FPStatus status);

    long countByPatient_CodeAndStatus(Integer patientCode, FPStatus status);

    List<FamilyPlanning> findByPatient_CodeAndStatus(Integer patientCode, FPStatus status);

    Page<FamilyPlanning> findByRegistrationDateBetween(LocalDateTime from, LocalDateTime to, Pageable pageable);

    @Query("""
        SELECT f FROM FamilyPlanning f
        WHERE (:patientId IS NULL OR f.patient.code = :patientId)
          AND (:methodCode IS NULL OR f.currentMethod.code = :methodCode)
          AND (:status IS NULL OR f.status = :status)
          AND (:fromDate IS NULL OR f.registrationDate >= :fromDate)
          AND (:toDate IS NULL OR f.registrationDate <= :toDate)
        ORDER BY f.registrationDate DESC
    """)
    Page<FamilyPlanning> searchFamilyPlannings(
        @Param("patientId") Integer patientId,
        @Param("methodCode") String methodCode,
        @Param("status") FPStatus status,
        @Param("fromDate") LocalDateTime fromDate,
        @Param("toDate") LocalDateTime toDate,
        Pageable pageable
    );

    @Query("""
        SELECT f FROM FamilyPlanning f
        JOIN f.patient p
        WHERE (:patientId IS NULL OR p.code = :patientId)
          AND (:patientSearch IS NULL OR
               LOWER(CONCAT(p.firstName, ' ', p.secondName)) LIKE LOWER(CONCAT('%', :patientSearch, '%')) OR
               CAST(p.code AS string) = :patientSearch)
          AND (:methodCode IS NULL OR f.currentMethod.code = :methodCode)
          AND (:status IS NULL OR f.status = :status)
          AND (:registrationFrom IS NULL OR f.registrationDate >= :registrationFrom)
          AND (:registrationTo IS NULL OR f.registrationDate <= :registrationTo)
          AND (
              (:visitFrom IS NULL AND :visitTo IS NULL AND :visitTypeCode IS NULL) OR
              EXISTS (
                  SELECT v.id FROM FamilyPlanningVisit v
                  WHERE v.familyPlanning = f
                    AND (:visitFrom IS NULL OR v.visitDate >= :visitFrom)
                    AND (:visitTo IS NULL OR v.visitDate <= :visitTo)
                    AND (:visitTypeCode IS NULL OR v.visitType.code = :visitTypeCode)
              )
          )
        ORDER BY f.registrationDate DESC
    """)
    Page<FamilyPlanning> searchFamilyPlanningsByFilters(
        @Param("patientId") Integer patientId,
        @Param("patientSearch") String patientSearch,
        @Param("methodCode") String methodCode,
        @Param("status") FPStatus status,
        @Param("registrationFrom") LocalDateTime registrationFrom,
        @Param("registrationTo") LocalDateTime registrationTo,
        @Param("visitFrom") LocalDateTime visitFrom,
        @Param("visitTo") LocalDateTime visitTo,
        @Param("visitTypeCode") String visitTypeCode,
        Pageable pageable
    );
}
