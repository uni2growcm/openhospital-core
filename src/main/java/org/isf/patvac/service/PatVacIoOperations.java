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
package org.isf.patvac.service;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Optional;

import org.isf.patvac.model.PatientVaccine;
import org.isf.utils.db.TranslateOHServiceException;
import org.isf.utils.exception.OHServiceException;
import org.isf.utils.time.TimeTools;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(rollbackFor = OHServiceException.class)
@TranslateOHServiceException
public class PatVacIoOperations {

	private PatVacIoOperationRepository repository;

	public PatVacIoOperations(PatVacIoOperationRepository patVacIoOperationRepository) {
		this.repository = patVacIoOperationRepository;
	}

	/**
	 * Returns all {@link PatientVaccine}s of today or one week ago
	 *
	 * @param minusOneWeek - if {@code true} return the last week
	 * @return the list of {@link PatientVaccine}s
	 * @throws OHServiceException
	 */
	public List<PatientVaccine> getPatientVaccine(boolean minusOneWeek) throws OHServiceException {
		LocalDateTime timeTo = TimeTools.getDateToday24();
		LocalDateTime timeFrom = TimeTools.getDateToday0();

		if (minusOneWeek) {
			timeFrom = timeFrom.minusWeeks(1);
		}

		return getPatientVaccine(null, null, timeFrom, timeTo, 'A', null, null);
	}

	/**
	 * Returns all {@link PatientVaccine}s within {@code dateFrom} and
	 * {@code dateTo}
	 *
	 * @param vaccineTypeCode
	 * @param vaccineCode
	 * @param dateFrom
	 * @param dateTo
	 * @param sex
	 * @param ageFrom
	 * @param ageTo
	 * @return the list of {@link PatientVaccine}s
	 * @throws OHServiceException
	 */
	public List<PatientVaccine> getPatientVaccine(
			String vaccineTypeCode,
			String vaccineCode,
			LocalDateTime dateFrom,
			LocalDateTime dateTo,
			char sex,
			Integer ageFrom,
			Integer ageTo) throws OHServiceException {
		return repository.findAllByCodesAndDatesAndSexAndAges(vaccineTypeCode, vaccineCode, TimeTools.truncateToSeconds(dateFrom),
		                                                      TimeTools.truncateToSeconds(dateTo), sex, ageFrom, ageTo);
	}

	/**
	 * Returns a page of {@link PatientVaccine}s filtered by vaccine type, vaccine, date range, sex and age.
	 *
	 * @param vaccineTypeCode the vaccine type code
	 * @param vaccineCode the vaccine code
	 * @param dateFrom the start date
	 * @param dateTo the end date
	 * @param sex the patient sex
	 * @param ageFrom the minimum age
	 * @param ageTo the maximum age
	 * @param pageable the pagination information
	 * @return a page of {@link PatientVaccine}s
	 * @throws OHServiceException
	 */
	public Page<PatientVaccine> getPatientVaccinePage(String vaccineTypeCode, String vaccineCode, LocalDateTime dateFrom, LocalDateTime dateTo,
		char sex, Integer ageFrom, Integer ageTo, Pageable pageable) throws OHServiceException {
		return repository.findAllByCodesAndDatesAndSexAndAgesWithPagination(
			vaccineTypeCode, vaccineCode, TimeTools.truncateToSeconds(dateFrom), TimeTools.truncateToSeconds(dateTo), sex, ageFrom, ageTo, pageable);
	}

	public List<PatientVaccine> findForPatient(int patientCode) {
		return repository.findByPatient_code(patientCode);
	}

	/**
	 * Inserts a {@link PatientVaccine} object.
	 *
	 * @param patVac - the {@link PatientVaccine} to insert
	 * @return the newly inserted {@link PatientVaccine} object.
	 * @throws OHServiceException
	 */
	public PatientVaccine newPatientVaccine(PatientVaccine patVac) throws OHServiceException {
		return repository.save(patVac);
	}

	/**
	 * Updates a {@link PatientVaccine}.
	 *
	 * @param patVac - the {@link PatientVaccine} to update
	 * @return the newly updated {@link PatientVaccine} object.
	 * @throws OHServiceException
	 */
	public PatientVaccine updatePatientVaccine(PatientVaccine patVac) throws OHServiceException {
		return repository.save(patVac);
	}

	/**
	 * Delete a {@link PatientVaccine}.
	 *
	 * @param patVac - the {@link PatientVaccine} to delete
	 * @throws OHServiceException
	 */
	public void deletePatientVaccine(PatientVaccine patVac) throws OHServiceException {
		repository.delete(patVac);
	}

	/**
	 * Returns the max progressive number within specified year or within current year if {@code 0}.
	 *
	 * @param year
	 * @return {@code int} - the progressive number in the year
	 * @throws OHServiceException
	 */
	public int getProgYear(int year) throws OHServiceException {
		Integer progYear = year != 0 ?
				repository.findMaxCodeWhereVaccineDate(getBeginningOfYear(year), getBeginningOfYear(year + 1)) :
				repository.findMaxCode();

		return progYear == null ? 0 : progYear;
	}

	/**
	 * Checks if the code is already in use.
	 *
	 * @param code - the patient vaccine code
	 * @return {@code true} if the code is already in use, {@code false} otherwise
	 * @throws OHServiceException
	 */
	public boolean isCodePresent(Integer code) throws OHServiceException {
		return repository.existsById(code);
	}

	public Optional<PatientVaccine> getPatientVaccine(Integer code) throws OHServiceException {
		return repository.findById(code);
	}
	
	private LocalDateTime getBeginningOfYear(int year) {
		return LocalDateTime.of(year, Month.JANUARY, 1, 0, 0, 0);
	}
	/**
	 * Returns a page of {@link PatientVaccine}s filtered by vaccine type, vaccine, date range, sex, age,
	 * patient search and village.
	 *
	 * @param vaccineTypeCode the vaccine type code
	 * @param vaccineCode the vaccine code
	 * @param dateFrom the start date
	 * @param dateTo the end date
	 * @param sex the patient sex
	 * @param ageFrom the minimum age
	 * @param ageTo the maximum age
	 * @param patientSearchText the patient name or code to search
	 * @param villageText the village to filter
	 * @param pageable the pagination information
	 * @return a page of {@link PatientVaccine}s
	 * @throws OHServiceException
	 */
	public Page<PatientVaccine> getPatientVaccinePage(String vaccineTypeCode, String vaccineCode, LocalDateTime dateFrom, LocalDateTime dateTo,
		char sex, Integer ageFrom, Integer ageTo, String patientSearchText, String villageText, Pageable pageable) throws OHServiceException {
		return repository.findAllByCodesAndDatesAndSexAndAgesWithPagination(
			vaccineTypeCode, vaccineCode, TimeTools.truncateToSeconds(dateFrom),
			TimeTools.truncateToSeconds(dateTo), sex, ageFrom, ageTo, patientSearchText, villageText, pageable);
	}

	/**
	 * Returns all {@link PatientVaccine}s filtered by vaccine type, vaccine, date range, sex, age,
	 * patient search and village.
	 *
	 * @param vaccineTypeCode the vaccine type code
	 * @param vaccineCode the vaccine code
	 * @param dateFrom the start date
	 * @param dateTo the end date
	 * @param sex the patient sex
	 * @param ageFrom the minimum age
	 * @param ageTo the maximum age
	 * @param patientSearchText the patient name or code to search
	 * @param villageText the village to filter
	 * @return the list of {@link PatientVaccine}s
	 * @throws OHServiceException
	 */
	public List<PatientVaccine> getPatientVaccineList(String vaccineTypeCode, String vaccineCode, LocalDateTime dateFrom, LocalDateTime dateTo,
		char sex, Integer ageFrom, Integer ageTo, String patientSearchText, String villageText) throws OHServiceException {
		return repository.findAllByFilter(
			vaccineTypeCode, vaccineCode, TimeTools.truncateToSeconds(dateFrom),
			TimeTools.truncateToSeconds(dateTo), sex, ageFrom, ageTo, patientSearchText, villageText);
	}
}