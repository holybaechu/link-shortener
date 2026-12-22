package com.example.linkshortener.domain.link.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import lombok.Data;

@Data
public class LinkUpdateRequest {
	@NotBlank
	@Size(max=50)
	private String slug;
	@NotNull
	@Size(max=2048)
	@URL(protocol="https", message="올바른 URL이 아닙니다")
	private String url;
}
