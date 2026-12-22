package com.example.linkshortener.domain.visit.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.linkshortener.domain.visit.dto.VisitResponse;
import com.example.linkshortener.domain.visit.service.VisitService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class VisitController {
	private final VisitService visitService;

	// 301 쓰면 브라우저가 캐시해서 방문수가 안 올라감 -> 302
	@GetMapping("/l/{slug}")
	public ResponseEntity<Void> redirect(
			@PathVariable(name="slug") String slug,
			@RequestHeader(name=HttpHeaders.REFERER, required=false) String referer,
			@RequestHeader(name=HttpHeaders.USER_AGENT, required=false) String userAgent
	){
		String url = visitService.recordVisit(slug, referer, userAgent);
		return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, url).build();
	}

	@GetMapping("/api/links/{slug}/visits")
	public ResponseEntity<List<VisitResponse>> getVisits(
			@PathVariable(name="slug") String slug,
			@RequestParam(name="password", required=false) String password
	){
		return ResponseEntity.ok(visitService.getVisits(slug, password));
	}
}
