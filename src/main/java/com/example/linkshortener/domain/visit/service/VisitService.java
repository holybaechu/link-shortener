package com.example.linkshortener.domain.visit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.linkshortener.domain.link.entity.Link;
import com.example.linkshortener.domain.link.service.LinkService;
import com.example.linkshortener.domain.visit.dto.VisitResponse;
import com.example.linkshortener.domain.visit.entity.LinkVisit;
import com.example.linkshortener.domain.visit.repository.LinkVisitRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VisitService {
	private final LinkVisitRepository linkVisitRepository;
	private final LinkService linkService;

	@Transactional
	public String recordVisit(String slug, String referer, String userAgent) {
		Link link = linkService.findActiveLink(slug);

		link.increaseClickCount(); // Transactional 변경 감지로 저장
		LinkVisit visit = LinkVisit.builder()
				.link(link)
				.referer(truncate(referer))
				.userAgent(truncate(userAgent))
				.build();
		linkVisitRepository.save(visit);
		return link.getUrl();
	}

	public List<VisitResponse> getVisits(String slug, String password) {
		Link link = linkService.findLink(slug, password);
		return linkVisitRepository.findByLinkOrderByVisitedAtDesc(link).stream()
				.map(VisitResponse::new)
				.toList();
	}

	// 컬럼 길이(1024)보다 길면 저장할 때 에러나서 자름
	private String truncate(String value) {
		if (value == null || value.length() <= 1024) return value;
		return value.substring(0, 1024);
	}
}
