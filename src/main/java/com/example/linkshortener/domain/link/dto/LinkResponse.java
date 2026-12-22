package com.example.linkshortener.domain.link.dto;

import java.time.Instant;

import com.example.linkshortener.domain.link.entity.Link;

import lombok.Getter;

@Getter
public class LinkResponse {
	private String slug;
	private String url;
	private int clickCount;
	private Instant expiresAt;

	public LinkResponse(Link link) {
		this.slug = link.getSlug();
		this.url = link.getUrl();
		this.clickCount = link.getClickCount();
		this.expiresAt = link.getExpiresAt();
	}
}
