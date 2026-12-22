package com.example.linkshortener.global.error.exception;

@SuppressWarnings("serial")
public class LinkExpiredException extends RuntimeException {
	public LinkExpiredException() {
        super("만료된 링크입니다.");
    }
}
