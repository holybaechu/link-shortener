package com.example.linkshortener.domain.link.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.linkshortener.domain.link.dto.LinkRequest;
import com.example.linkshortener.domain.link.dto.LinkResponse;
import com.example.linkshortener.domain.link.dto.LinkUpdateRequest;
import com.example.linkshortener.domain.link.service.LinkService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/links")
public class LinkController {
	private final LinkService linkService;

	@PostMapping()
	public ResponseEntity<LinkResponse> addLink(@Valid @RequestBody LinkRequest link){
		LinkResponse response = linkService.addLink(link);
		// Location 헤더에 만들어진 링크 주소를 넣어준다
		return ResponseEntity.created(URI.create("/api/links/" + response.getSlug())).body(response);
	}

	@GetMapping("/{slug}")
	public ResponseEntity<LinkResponse> getLink(@PathVariable(name="slug") String slug){
		return ResponseEntity.ok(linkService.getLink(slug));
	}

	@PutMapping("/{slug}")
	public ResponseEntity<LinkResponse> updateLink(
			@PathVariable(name="slug") String slug,
			@RequestParam(name="password", required=false) String password,
			@Valid @RequestBody LinkUpdateRequest newLink
	){
		return ResponseEntity.ok(linkService.updateLink(slug, password, newLink)); // 수정된 결과를 Response
	}

	@DeleteMapping("/{slug}")
	public ResponseEntity<Void> deleteLink(
			@PathVariable(name="slug") String slug,
			@RequestParam(name="password", required=false) String password
	){
		linkService.deleteLink(slug, password);
		return ResponseEntity.noContent().build();
	}
}
