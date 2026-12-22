package com.example.linkshortener.domain.link.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.NoSuchElementException;
import java.util.Random;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.linkshortener.domain.link.dto.LinkRequest;
import com.example.linkshortener.domain.link.dto.LinkResponse;
import com.example.linkshortener.domain.link.dto.LinkUpdateRequest;
import com.example.linkshortener.domain.link.entity.Link;
import com.example.linkshortener.domain.link.repository.LinkRepository;
import com.example.linkshortener.global.error.exception.DuplicateSlugException;
import com.example.linkshortener.global.error.exception.InvalidExpiryException;
import com.example.linkshortener.global.error.exception.InvalidPasswordException;
import com.example.linkshortener.global.error.exception.LinkExpiredException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LinkService {

	private static final Duration MAX_EXPIRY = Duration.ofDays(7);

	private final LinkRepository linkRepository;
	private final Clock clock;
	private final Random random = new Random();

	@Transactional
	public LinkResponse addLink(LinkRequest request) {
		Instant expiresAt = resolveExpiresAt(request.getExpiresAt());

		String slug = request.getSlug();
		if (slug == null || slug.isBlank()) {
			// 겹치지 않을 때까지 다시 뽑기
			do {
				slug = randomSlug();
			} while (linkRepository.existsBySlug(slug));
		} else if (linkRepository.existsBySlug(slug)) {
			throw new DuplicateSlugException(slug);
		}

		// Request DTO를 Entity 객체로 변환
		Link link = Link.builder()
				.slug(slug)
				.url(request.getUrl())
				.password(request.getPassword())
				.expiresAt(expiresAt)
				.build();
		Link savedLink = linkRepository.save(link);
		return new LinkResponse(savedLink);
	}

	private Instant resolveExpiresAt(Instant requested) {
		Instant now = Instant.now(clock);
		Instant max = now.plus(MAX_EXPIRY);
		if (requested == null) return max;
		if (!requested.isAfter(now)) throw new InvalidExpiryException("만료 시각은 현재 이후여야 합니다.");
		if (requested.isAfter(max)) throw new InvalidExpiryException("만료 시각은 최대 일주일 뒤까지만 설정할 수 있습니다.");
		return requested;
	}

	private String randomSlug() {
		String chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 6; i++) {
			sb.append(chars.charAt(random.nextInt(chars.length())));
		}
		return sb.toString();
	}

	public LinkResponse getLink(String slug) {
		return new LinkResponse(findActiveLink(slug));
	}

	// 만료된 링크는 제외. VisitService에서도 써야 해서 public
	public Link findActiveLink(String slug) {
		Link link = linkRepository.findBySlug(slug)
				.orElseThrow(NoSuchElementException::new);

		if (link.isExpired(clock)) throw new LinkExpiredException();
		return link;
	}

	// VisitService에서도 써야 해서 public
	public Link findLink(String slug, String password) {
		Link link = linkRepository.findBySlug(slug)
				.orElseThrow(NoSuchElementException::new);

		if(!link.getPassword().equals(password)) throw new InvalidPasswordException();
		return link;
	}

	@Transactional
	public LinkResponse updateLink(String slug, String password, LinkUpdateRequest request) {
		Link link = findLink(slug, password);

		// slug를 바꾸는 경우에만 중복 체크
		if (!slug.equals(request.getSlug()) && linkRepository.existsBySlug(request.getSlug()))
			throw new DuplicateSlugException(request.getSlug());

		link.update(request.getSlug(), request.getUrl()); // 트랜잭션 끝나면 변경 감지로 저장됨
		return new LinkResponse(link);
	}

	@Transactional
	public void deleteLink(String slug, String password) {
		Link link = findLink(slug, password);
		linkRepository.delete(link);
	}

	// 1분마다 만료된 링크 삭제 (방문 기록도 같이 지워짐)
	@Scheduled(fixedDelay = 60000)
	@Transactional
	public void deleteExpiredLinks() {
		linkRepository.deleteExpiredLinks(Instant.now(clock));
	}
}
