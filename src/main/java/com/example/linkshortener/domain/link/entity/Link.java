package com.example.linkshortener.domain.link.entity;

import java.time.Clock;
import java.time.Instant;

import com.example.linkshortener.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Entity
@Table(name="links")
public class Link extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable=false, unique=true)
	private String slug;
	@Column(nullable=false, length=2048)
	private String url;
	@Column(nullable=false)
	private String password;
	@Column(nullable=false)
	private int clickCount;
	@Column(nullable = false)
	private Instant expiresAt;

	public void update(String slug, String url) {
		this.slug = slug;
		this.url = url;
	}

	public void increaseClickCount() {
		this.clickCount++;
	}
	
	public boolean isExpired(Clock clock) {
		return Instant.now(clock).isAfter(expiresAt);
	}
}
