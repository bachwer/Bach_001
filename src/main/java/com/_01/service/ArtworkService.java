package com._01.service;

import com._01.entity.Artwork;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ArtworkService {
    Page<Artwork> getAllArtworks(Pageable pageable);
    Page<Artwork> searchArtworks(String keyword, Pageable pageable);
    Page<Artwork> searchArtworks(String keyword, Long categoryId, Pageable pageable);
    Optional<Artwork> getArtworkById(Long id);
    void saveArtwork(Artwork artwork);
    void updateArtwork(Artwork artwork);
    void deleteArtwork(Long id);
}
