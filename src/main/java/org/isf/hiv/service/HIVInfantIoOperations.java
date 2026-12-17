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
package org.isf.hiv.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.isf.hiv.model.HIVInfant;
import org.isf.hiv.model.HIVInfant.HIVInfantStatus;
import org.isf.hiv.model.HIVInfant.FeedingType;
import org.isf.patient.model.Patient;
import org.isf.utils.db.TranslateOHServiceException;
import org.isf.utils.exception.OHServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

/**
 * Service class for HIV infant database operations.
 * This class handles all CRUD operations and data access for HIV-exposed infants.
 *
 * @author Open Hospital Team
 * @version 1.0
 */
@Service
@Transactional(rollbackFor = OHServiceException.class)
@TranslateOHServiceException
public class HIVInfantIoOperations {

	@Autowired
	private HIVInfantIoOperationRepository repository;

	/**
	 * Saves a new HIV infant record to the database.
	 *
	 * @param infant the HIVInfant object to be saved
	 * @return the saved HIVInfant object with generated ID
	 * @throws OHServiceException if an error occurs during the save operation
	 */
	public HIVInfant saveInfant(HIVInfant infant) throws OHServiceException {
		validateInfant(infant);
		return repository.save(infant);
	}

	/**
	 * Updates an existing HIV infant record in the database.
	 *
	 * @param infant the HIVInfant object containing updated data
	 * @return the updated HIVInfant object
	 * @throws OHServiceException if an error occurs during the update operation
	 */
	public HIVInfant updateInfant(HIVInfant infant) throws OHServiceException {
		validateInfant(infant);
		return repository.save(infant);
	}

	private void validateInfant(HIVInfant infant) {
		if (infant.getPatient() == null || infant.getMother() == null) {
			throw new IllegalArgumentException("maternity.hiv.parent_required");
		}
		if (infant.getPatient().getCode().equals(infant.getMother().getCode())) {
			throw new IllegalArgumentException("maternity.hiv.parent_same_as_patient");
		}
		if (infant.getRegistrationDate() == null || infant.getRegistrationDate().isAfter(LocalDateTime.now())) {
			throw new IllegalArgumentException("maternity.hiv.registration_future_error");
		}
		if (infant.getStatus() == null) {
			throw new IllegalArgumentException("maternity.hiv.status_required");
		}
		if (infant.getGestationalAge() != null && (infant.getGestationalAge() < 0 || infant.getGestationalAge() > 42)) {
			throw new IllegalArgumentException("maternity.hiv.gestational_age_error");
		}
		if (infant.getFollowUpStartDate() == null || (infant.getFollowUpEndDate() != null
			&& infant.getFollowUpEndDate().isBefore(infant.getFollowUpStartDate()))) {
			throw new IllegalArgumentException("maternity.hiv.follow_up_dates_error");
		}
	}

	/**
	 * Deletes an HIV infant record from the database.
	 * This operation will cascade delete all associated visits.
	 *
	 * @param infant the HIVInfant object to be deleted
	 * @throws OHServiceException if an error occurs during the delete operation
	 */
	public void deleteInfant(HIVInfant infant) throws OHServiceException {
		repository.delete(infant);
	}

	/**
	 * Finds an HIV infant record by its unique identifier.
	 *
	 * @param id the infant ID to search for
	 * @return the found HIVInfant object, or null if no infant exists with the given ID
	 * @throws OHServiceException if an error occurs during the search operation
	 */
	public HIVInfant findInfantById(Integer id) throws OHServiceException {
		return repository.findById(id).orElse(null);
	}

	/**
	 * Retrieves all HIV infants associated with a specific patient.
	 * A patient may have multiple HIV infant records (e.g., multiple pregnancies).
	 *
	 * @param patientCode the unique identifier of the parent patient
	 * @return a list of HIVInfant objects associated with the specified patient
	 * @throws OHServiceException if an error occurs during the search operation
	 */
	public List<HIVInfant> findInfantsByPatientCode(Integer patientCode) throws OHServiceException {
		return repository.findByPatient_Code(patientCode);
	}

	/**
	 * Retrieves all HIV infant records with pagination support.
	 *
	 * @param pageable pagination information (page number, page size, sorting)
	 * @return a Page object containing the requested page of HIVInfant objects
	 * @throws OHServiceException if an error occurs during the search operation
	 */
	public Page<HIVInfant> findAllInfants(Pageable pageable) throws OHServiceException {
		return repository.findAll(pageable);
	}

	/**
	 * Retrieves paginated HIV infant records filtered by follow-up status.
	 *
	 * @param status the follow-up status (ACTIVE, LOST, DECEASED, TRANSFERRED)
	 * @param pageable pagination information (page number, page size, sorting)
	 * @return a Page object containing the filtered HIVInfant objects
	 * @throws OHServiceException if an error occurs during the search operation
	 */
	public Page<HIVInfant> findInfantsByStatus(HIVInfantStatus status, Pageable pageable) throws OHServiceException {
		return repository.findByStatus(status, pageable);
	}

	/**
	 * Retrieves paginated HIV infant records using multiple search criteria.
	 * All parameters are optional - null values are ignored in the filter.
	 *
	 * @param patientCode filter by patient code (optional, null for all patients)
	 * @param status filter by follow-up status (optional, null for all statuses)
	 * @param feedingType filter by feeding type (optional, null for all types)
	 * @param dateFrom start of registration date range (inclusive, optional)
	 * @param dateTo end of registration date range (inclusive, optional)
	 * @param startDateFrom start of follow-up date range (inclusive, optional)
	 * @param startDateTo end of follow-up date range (inclusive, optional)
	 * @param pageable pagination information (page number, page size, sorting)
	 * @return a Page object containing the filtered HIVInfant objects
	 * @throws OHServiceException if an error occurs during the search operation
	 */
	public Page<HIVInfant> findInfantsByFilters(
		Integer patientCode,
		HIVInfantStatus status,
		FeedingType feedingType,
		LocalDate dateFrom,
		LocalDate dateTo,
		LocalDate startDateFrom,
		LocalDate startDateTo,
		Pageable pageable) throws OHServiceException {
		return repository.findByFilters(
			patientCode, status, feedingType,
			dateFrom, dateTo, startDateFrom, startDateTo, pageable);
	}

	public Page<HIVInfant> searchInfantsByFilters(
		String patientSearch,
		HIVInfantStatus status,
		FeedingType feedingType,
		LocalDate registrationFrom,
		LocalDate registrationTo,
		LocalDate followUpFrom,
		LocalDate followUpTo,
		LocalDate oldestBirthDate,
		LocalDate newestBirthDate,
		Pageable pageable) throws OHServiceException {
		return repository.findAll((root, query, criteriaBuilder) -> {
			List<Predicate> predicates = new ArrayList<>();
			Join<HIVInfant, Patient> patient = root.join("patient");

			if (patientSearch != null && !patientSearch.isBlank()) {
				String search = patientSearch.trim().toLowerCase(Locale.ROOT);
				String exactSearch = patientSearch.trim();
				String pattern = "%" + search + "%";
				Join<HIVInfant, Patient> mother = root.join("mother", JoinType.LEFT);
				List<Predicate> searchPredicates = new ArrayList<>();
				searchPredicates.add(
					criteriaBuilder.like(
						criteriaBuilder.lower(criteriaBuilder.concat(
							criteriaBuilder.concat(patient.get("firstName"), " "),
							patient.get("secondName"))),
						pattern));
				searchPredicates.add(criteriaBuilder.like(
						criteriaBuilder.lower(criteriaBuilder.concat(
							criteriaBuilder.concat(mother.get("firstName"), " "),
							mother.get("secondName"))),
						pattern));
				try {
					Integer patientCode = Integer.valueOf(exactSearch);
					searchPredicates.add(criteriaBuilder.equal(patient.get("code"), patientCode));
					searchPredicates.add(criteriaBuilder.equal(mother.get("code"), patientCode));
				} catch (NumberFormatException ignored) {
					// Patient IDs are optional search terms; non-numeric input matches names only.
				}
				predicates.add(criteriaBuilder.or(searchPredicates.toArray(Predicate[]::new)));
			}
			if (status != null) {
				predicates.add(criteriaBuilder.equal(root.get("status"), status));
			}
			if (feedingType != null) {
				predicates.add(criteriaBuilder.equal(root.get("feedingType"), feedingType));
			}
			if (registrationFrom != null) {
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(
					root.get("registrationDate"),
					registrationFrom.atStartOfDay()));
			}
			if (registrationTo != null) {
				predicates.add(criteriaBuilder.lessThanOrEqualTo(
					root.get("registrationDate"),
					registrationTo.atTime(LocalTime.MAX)));
			}
			if (followUpFrom != null) {
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(
					root.get("followUpStartDate"),
					followUpFrom));
			}
			if (followUpTo != null) {
				predicates.add(criteriaBuilder.lessThanOrEqualTo(
					root.get("followUpStartDate"),
					followUpTo));
			}
			if (oldestBirthDate != null) {
				predicates.add(criteriaBuilder.lessThanOrEqualTo(
					patient.get("birthDate"),
					oldestBirthDate));
			}
			if (newestBirthDate != null) {
				predicates.add(criteriaBuilder.greaterThan(
					patient.get("birthDate"),
					newestBirthDate));
			}

			query.orderBy(criteriaBuilder.desc(root.get("registrationDate")));
			return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
		}, pageable);
	}
}
