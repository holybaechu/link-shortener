package com.example.linkshortener.domain.visit.dto;

import java.time.LocalDateTime;

import com.example.linkshortener.domain.visit.entity.LinkVisit;

import lombok.Getter;

@Getter
public class VisitResponse {
	private LocalDateTime visitedAt;
	private String referer;
	private String userAgent;

	public VisitResponse(LinkVisit visit) {
		this.visitedAt = visit.getVisitedAt();
		this.referer = visit.getReferer();
		this.userAgent = visit.getUserAgent();
	}
}
