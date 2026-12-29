package com.gui.jhand.hand.stats.web;

import com.gui.jhand.hand.HandResultCriteria;
import com.gui.jhand.hand.stats.ResultsReportQuery;
import com.gui.jhand.user.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;

@RestController
@AllArgsConstructor
@RequestMapping("/v1/results")
class ResultsRestService {

	private final ResultsReportQuery query;

	private final CurrentUser currentUser;

	@GetMapping
	public ResponseEntity<ResultsReportResponse> getReport(@ModelAttribute HandResultCriteria criteria,
			@RequestParam(defaultValue = "UTC") ZoneId zone) {
		return ResponseEntity.ok(ResultsReportResponse.of(query.getReport(currentUser.getId(), criteria, zone)));
	}

}
