package com.example.linkshortener.domain.link.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import lombok.Data;

@Data
public class LinkRequest {
	@Size(max=50)
	private String slug; // 비워두면 서버에서 랜덤으로 만들어줌
	@NotNull
	@Size(max=2048)
	@URL(protocol="https", message="올바른 URL이 아닙니다")
	private String url;
	@NotBlank
	private String password;
	private Instant expiresAt; // 비워두면 최대 기간(일주일)으로 설정됨
}
