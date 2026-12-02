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
package org.isf.typology.service;

import org.isf.typology.model.Family;
import org.isf.typology.model.Typology;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TypologyIoOperationRepository extends JpaRepository<Typology, String> {

	Page<Typology> findAllByOrderByDescriptionAsc(Pageable pageable);

	List<Typology> findAllByFamilyOrderByDescriptionAsc(Family family);

	Optional<Typology> findByCodeIgnoreCase(String code);

	boolean existsByCodeIgnoreCase(String code);

	@Query("select t from Typology t where lower(trim(t.description)) = lower(trim(:description))")
	List<Typology> findByDescriptionIgnoreCaseTrimmed(@Param("description") String description);

	@Query("""
    SELECT t FROM Typology t
    WHERE (:family IS NULL OR t.family = :family)
      AND (
            :search IS NULL OR :search = ''
            OR LOWER(t.code) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%'))
          )
    ORDER BY t.description ASC
""")
	Page<Typology> searchTypologies(
		@Param("search") String search,
		@Param("family") Family family,
		Pageable pageable
	);
}
