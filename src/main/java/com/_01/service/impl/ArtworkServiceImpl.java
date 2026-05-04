package com._01.service.impl;

import com._01.entity.Artwork;
import com._01.repository.ArtworkRepository;
import com._01.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ArtworkServiceImpl implements ArtworkService {

    private final ArtworkRepository artworkRepository;

    @Override
    public Page<Artwork> getAllArtworks(Pageable pageable) {
        return artworkRepository.findAll(pageable);
    }

    @Override
    public Page<Artwork> searchArtworks(String keyword, Pageable pageable) {
        return artworkRepository.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCase(
                keyword, keyword, pageable);
    }

    @Override
    public Page<Artwork> searchArtworks(String keyword, Long categoryId, Pageable pageable) {
        if ((keyword == null || keyword.isBlank()) && categoryId != null) {
            return artworkRepository.findByCategoryId(categoryId, pageable);
        } else if (categoryId == null || categoryId == 0L) {
            return searchArtworks(keyword, pageable);
        } else {
            return artworkRepository.findByCategoryIdAndTitleContainingIgnoreCaseOrCategoryIdAndArtistContainingIgnoreCase(
                    categoryId, keyword, categoryId, keyword, pageable);
        }
    }

    @Override
    public Optional<Artwork> getArtworkById(Long id) {
        return artworkRepository.findById(id);
    }

    @Override
    public void saveArtwork(Artwork artwork) {
        artworkRepository.save(artwork);
    }

    @Override
    public void updateArtwork(Artwork artwork) {
        if (artworkRepository.existsById(artwork.getId())) {
            artworkRepository.save(artwork);
        } else {
            throw new RuntimeException("Artwork not found with id " + artwork.getId());
        }
    }



    @Override
    public void deleteArtwork(Long id) {
        artworkRepository.deleteById(id);
    }
}
