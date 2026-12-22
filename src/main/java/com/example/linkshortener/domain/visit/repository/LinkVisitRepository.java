package com.example.linkshortener.domain.visit.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.linkshortener.domain.link.entity.Link;
import com.example.linkshortener.domain.visit.entity.LinkVisit;

public interface LinkVisitRepository extends JpaRepository<LinkVisit, Long> {
	List<LinkVisit> findByLinkOrderByVisitedAtDesc(Link link);
}
