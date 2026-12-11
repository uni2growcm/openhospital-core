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
package org.isf.maternity.model;

import java.time.LocalDate;
import java.util.List;

public class PregnancyStats {

	private long totalCount;
	private long ongoingCount;
	private long completedCount;
	private long terminatedCount;
	private long highRiskCount;
	private long dueIn14DaysCount;
	private List<LocalDate> dueIn14DaysDates;
	private long visitsThisWeekCount;

	public PregnancyStats() {
	}

	public PregnancyStats(
		long totalCount,
		long ongoingCount,
		long completedCount,
		long terminatedCount,
		long highRiskCount,
		long dueIn14DaysCount,
		List<LocalDate> dueIn14DaysDates,
		long visitsThisWeekCount
	) {
		this.totalCount = totalCount;
		this.ongoingCount = ongoingCount;
		this.completedCount = completedCount;
		this.terminatedCount = terminatedCount;
		this.highRiskCount = highRiskCount;
		this.dueIn14DaysCount = dueIn14DaysCount;
		this.dueIn14DaysDates = dueIn14DaysDates;
		this.visitsThisWeekCount = visitsThisWeekCount;
	}

	public long getTotalCount() {
		return totalCount;
	}

	public void setTotalCount(long totalCount) {
		this.totalCount = totalCount;
	}

	public long getOngoingCount() {
		return ongoingCount;
	}

	public void setOngoingCount(long ongoingCount) {
		this.ongoingCount = ongoingCount;
	}

	public long getCompletedCount() {
		return completedCount;
	}

	public void setCompletedCount(long completedCount) {
		this.completedCount = completedCount;
	}

	public long getTerminatedCount() {
		return terminatedCount;
	}

	public void setTerminatedCount(long terminatedCount) {
		this.terminatedCount = terminatedCount;
	}

	public long getHighRiskCount() {
		return highRiskCount;
	}

	public void setHighRiskCount(long highRiskCount) {
		this.highRiskCount = highRiskCount;
	}

	public long getDueIn14DaysCount() {
		return dueIn14DaysCount;
	}

	public void setDueIn14DaysCount(long dueIn14DaysCount) {
		this.dueIn14DaysCount = dueIn14DaysCount;
	}

	public List<LocalDate> getDueIn14DaysDates() {
		return dueIn14DaysDates;
	}

	public void setDueIn14DaysDates(List<LocalDate> dueIn14DaysDates) {
		this.dueIn14DaysDates = dueIn14DaysDates;
	}

	public long getVisitsThisWeekCount() {
		return visitsThisWeekCount;
	}

	public void setVisitsThisWeekCount(long visitsThisWeekCount) {
		this.visitsThisWeekCount = visitsThisWeekCount;
	}
}
