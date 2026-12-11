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
package org.isf.maternity.manager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.isf.maternity.model.Pregnancy;
import org.isf.maternity.model.PregnancyStats;
import org.isf.maternity.model.PregnancyStatus;
import org.isf.maternity.model.RiskLevel;
import org.isf.maternity.service.PregnancyIoOperation;
import org.isf.utils.exception.OHServiceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.isf.generaldata.MessageBundle;
import org.isf.utils.exception.model.OHExceptionMessage;
import org.isf.utils.exception.model.OHSeverityLevel;

@Component
public class PregnancyBrowserManager {

	private final PregnancyIoOperation ioOperation;

	public PregnancyBrowserManager(PregnancyIoOperation ioOperation) {
		this.ioOperation = ioOperation;
	}

	/**
	 * Create a new pregnancy record.
	 *
	 * @param pregnancy the pregnancy entity
	 * @return created pregnancy
	 * @throws OHServiceException if creation fails
	 */
	public Pregnancy newPregnancy(Pregnancy pregnancy) throws OHServiceException {
		return ioOperation.newPregnancy(pregnancy);
	}

	/**
	 * Update an existing pregnancy record.
	 *
	 * @param pregnancy the pregnancy entity
	 * @return updated pregnancy
	 * @throws OHServiceException if update fails
	 */
	public Pregnancy updatePregnancy(Pregnancy pregnancy) throws OHServiceException {
		return ioOperation.updatePregnancy(pregnancy);
	}

	/**
	 * Delete a pregnancy record.
	 *
	 * @param pregnancy the pregnancy entity
	 * @throws OHServiceException if deletion fails
	 */
	public void deletePregnancy(Pregnancy pregnancy) throws OHServiceException {
		ioOperation.deletePregnancy(pregnancy);
	}

	/**
	 * Get pregnancies for a specific patient.
	 *
	 * @param patientCode patient identifier
	 * @return list of pregnancies
	 * @throws OHServiceException if retrieval fails
	 */
	public List<Pregnancy> getPregnanciesByPatient(Integer patientCode)
		throws OHServiceException {
		return ioOperation.getPregnanciesByPatient(patientCode);
	}

	/**
	 * Advanced pregnancy search with filters.
	 *
	 * @param patientCode patient filter (nullable)
	 * @param status pregnancy status (nullable)
	 * @param riskLevel risk level (nullable)
	 * @param fromDate start date (nullable)
	 * @param toDate end date (nullable)
	 * @param lmpDateFrom filter start date (optional)
	 * @param lmpDateTo filter end date (optional)
	 * @param page the page
	 * @param size the number of pregnancy for the page
	 * @return paginated results
	 * @throws OHServiceException if search fails
	 */
	public Page<Pregnancy> searchPregnancies(
		Integer patientCode,
		PregnancyStatus status,
		RiskLevel riskLevel,
		LocalDateTime fromDate,
		LocalDateTime toDate,
		LocalDateTime lmpDateFrom,
		LocalDateTime lmpDateTo,
		int page,
		int size
	) throws OHServiceException {
		Pageable pageable = PageRequest.of(page, size);
		return ioOperation.searchPregnancies(
			patientCode,
			status,
			riskLevel,
			fromDate,
			toDate,
			lmpDateFrom,
			lmpDateTo,
			pageable
		);
	}

	public Page<Pregnancy> searchPregnancies(
		Integer patientCode,
		String patientSearch,
		PregnancyStatus status,
		RiskLevel riskLevel,
		LocalDateTime fromDate,
		LocalDateTime toDate,
		LocalDateTime lmpDateFrom,
		LocalDateTime lmpDateTo,
		Integer ageFrom,
		Integer ageTo,
		int page,
		int size
	) throws OHServiceException {
		Pageable pageable = PageRequest.of(page, size);
		return ioOperation.searchPregnancies(
			patientCode,
			patientSearch,
			status,
			riskLevel,
			fromDate,
			toDate,
			lmpDateFrom,
			lmpDateTo,
			ageFrom,
			ageTo,
			pageable
		);
	}

	public List<Pregnancy> findAllFiltered(
		Integer patientCode,
		String patientSearch,
		RiskLevel riskLevel,
		LocalDateTime fromDate,
		LocalDateTime toDate,
		LocalDateTime lmpDateFrom,
		LocalDateTime lmpDateTo,
		Integer ageFrom,
		Integer ageTo
	) throws OHServiceException {
		return ioOperation.findAllFiltered(
			patientCode,
			patientSearch,
			riskLevel,
			fromDate,
			toDate,
			lmpDateFrom,
			lmpDateTo,
			ageFrom,
			ageTo
		);
	}

	public Map<Integer, LocalDate> getNextVisitDatesByPregnancyIds(Collection<Integer> pregnancyIds)
		throws OHServiceException {
		return ioOperation.getNextVisitDatesByPregnancyIds(pregnancyIds);
	}

	public Map<Integer, LocalDateTime> getDeliveryDatesByPregnancyIds(Collection<Integer> pregnancyIds)
		throws OHServiceException {
		return ioOperation.getDeliveryDatesByPregnancyIds(pregnancyIds);
	}

	public PregnancyStats getPregnancyStats(
		Integer patientCode,
		String patientSearch,
		RiskLevel riskLevel,
		LocalDateTime fromDate,
		LocalDateTime toDate,
		LocalDateTime lmpDateFrom,
		LocalDateTime lmpDateTo,
		Integer ageFrom,
		Integer ageTo
	) throws OHServiceException {
		List<Pregnancy> filtered = ioOperation.findAllFiltered(
			patientCode,
			patientSearch,
			riskLevel,
			fromDate,
			toDate,
			lmpDateFrom,
			lmpDateTo,
			ageFrom,
			ageTo
		);

		List<Integer> ongoingIds = filtered.stream()
			.filter(p -> p.getStatus() == PregnancyStatus.ONGOING && p.getId() != null)
			.map(Pregnancy::getId)
			.toList();
		Map<Integer, LocalDate> nextVisitDates = ioOperation.getNextVisitDatesByPregnancyIds(ongoingIds);

		LocalDate today = LocalDate.now();
		LocalDate in14Days = today.plusDays(14);
		LocalDate in7Days = today.plusDays(7);

		long ongoingCount = 0;
		long completedCount = 0;
		long terminatedCount = 0;
		long highRiskCount = 0;
		long dueIn14DaysCount = 0;
		long visitsThisWeekCount = 0;
		List<LocalDate> dueDates = new ArrayList<>();

		for (Pregnancy pregnancy : filtered) {
			PregnancyStatus status = pregnancy.getStatus();
			if (status == PregnancyStatus.ONGOING) {
				ongoingCount++;
				if (pregnancy.getRiskLevel() == RiskLevel.HIGH) {
					highRiskCount++;
				}
				LocalDateTime edd = pregnancy.getEddScan() != null ? pregnancy.getEddScan() : pregnancy.getEddLmp();
				if (edd != null) {
					LocalDate eddDate = edd.toLocalDate();
					if (!eddDate.isBefore(today) && !eddDate.isAfter(in14Days)) {
						dueIn14DaysCount++;
						dueDates.add(eddDate);
					}
				}
				LocalDate nextVisit = nextVisitDates.get(pregnancy.getId());
				if (nextVisit != null && !nextVisit.isBefore(today) && !nextVisit.isAfter(in7Days)) {
					visitsThisWeekCount++;
				}
			} else if (status == PregnancyStatus.COMPLETED) {
				completedCount++;
			} else if (status == PregnancyStatus.TERMINATED) {
				terminatedCount++;
			}
		}

		return new PregnancyStats(
			filtered.size(),
			ongoingCount,
			completedCount,
			terminatedCount,
			highRiskCount,
			dueIn14DaysCount,
			dueDates,
			visitsThisWeekCount
		);
	}

	/**
	 * Get pregnancies created in a date range.
	 *
	 * @param fromDate start date
	 * @param toDate end date
	 * @param page the page
	 * @param size the number of pregnancy for the page
	 * @return paginated pregnancies
	 * @throws OHServiceException if retrieval fails
	 */
	public Page<Pregnancy> getPregnanciesByDateRange(
		LocalDateTime fromDate,
		LocalDateTime toDate,
		int page,
		int size
	) throws OHServiceException {
		Pageable pageable = PageRequest.of(page, size);
		return ioOperation.getPregnanciesByDateRange(fromDate, toDate, pageable);
	}

	/**
	 * Get latest pregnancy for a patient and status.
	 *
	 * @param patientCode patient identifier
	 * @param status pregnancy status
	 * @return latest pregnancy or null
	 * @throws OHServiceException if retrieval fails
	 */
	public Pregnancy getLatestPregnancyByPatientAndStatus(
		Integer patientCode,
		PregnancyStatus status
	) throws OHServiceException {
		return ioOperation.getLatestPregnancyByPatientAndStatus(patientCode, status);
	}

	/**
	 * Count pregnancies by patient and status.
	 *
	 * @param patientCode patient identifier
	 * @param status pregnancy status
	 * @return number of pregnancies
	 * @throws OHServiceException if operation fails
	 */
	public long countPregnanciesByPatientAndStatus(
		Integer patientCode,
		PregnancyStatus status
	) throws OHServiceException {
		return ioOperation.countPregnanciesByPatientAndStatus(patientCode, status);
	}

	/**
	 * Check if a patient has an active pregnancy.
	 *
	 * @param patientCode patient identifier
	 * @return true if active pregnancy exists
	 * @throws OHServiceException if check fails
	 */
	public boolean hasActivePregnancy(Integer patientCode)
		throws OHServiceException {
		return ioOperation.hasActivePregnancy(patientCode);
	}

	/**
	 * Close a pregnancy (mark as Completed or Terminated).
	 *
	 * @param pregnancyId pregnancy identifier
	 * @param status new status
	 * @return updated pregnancy
	 * @throws OHServiceException if update fails
	 */
	public Pregnancy closePregnancy(Integer pregnancyId, PregnancyStatus status)
		throws OHServiceException {
		return ioOperation.closePregnancy(pregnancyId, status);
	}

	/**
	 * Validates obstetric history consistency.
	 *
	 * @param pregnancy the pregnancy to validate
	 * @throws OHServiceException if validation fails
	 */
	private void validateObstetricHistory(Pregnancy pregnancy) throws OHServiceException {
		Integer gravidity = pregnancy.getGravidity();
		Integer term = pregnancy.getTermDeliveries();
		Integer preterm = pregnancy.getPretermDeliveries();
		Integer miscarriages = pregnancy.getMiscarriages();

		if (gravidity != null && term != null && preterm != null && miscarriages != null) {
			int sum = term + preterm + miscarriages;
			if (!gravidity.equals(sum)) {
				String message = MessageBundle.formatMessage(
					"angal.maternity.gravidity.invalid.msg",
					gravidity, sum
				);
				throw new OHServiceException(
					new OHExceptionMessage(message)
				);
			}
		}
	}
}