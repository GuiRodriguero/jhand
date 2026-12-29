package com.gui.jhand.hand.stats;

import com.gui.jhand.hand.HandResultCriteria;
import com.gui.jhand.hand.HandResultQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class ResultsReportQuery {

	private final HandResultQuery handResultQuery;

	public ResultsReport getReport(UUID userId, HandResultCriteria criteria, ZoneId zone) {
		return ResultsReport.of(handResultQuery.findAllOutcomes(userId, criteria), zone);
	}

}
