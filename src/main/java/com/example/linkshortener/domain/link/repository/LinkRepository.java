package com.example.linkshortener.domain.link.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.linkshortener.domain.link.entity.Link;

public interface LinkRepository extends JpaRepository<Link, Long> {
	Optional<Link> findBySlug(String slug);
	boolean existsBySlug(String slug);

	@Modifying
	@Query("delete from Link l where l.expiresAt < :now")
	void deleteExpiredLinks(@Param("now") Instant now);
}
