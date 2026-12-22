package com.example.linkshortener.global.error.exception;

@SuppressWarnings("serial")
public class DuplicateSlugException extends RuntimeException {
	public DuplicateSlugException(String slug) {
        super("이미 사용 중인 slug입니다: " + slug);
    }
}
