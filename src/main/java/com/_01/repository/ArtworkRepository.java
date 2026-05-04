package com._01.repository;

import com._01.entity.Artwork;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Long> {

    Page<Artwork> findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(
            String title, String artist, Pageable pageable);

    Page<Artwork> findByCategoryId(Long categoryId, Pageable pageable);


    Page<Artwork> findByCategoryIdAndTitleContainingIgnoreCaseOrCategoryIdAndArtistContainingIgnoreCase(
            Long catId1, String title, Long catId2, String artist, Pageable pageable);
}