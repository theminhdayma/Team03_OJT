package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.GenreRequestDTO;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpConflict;
import com.ra.base_spring_boot.model.Genre;
import com.ra.base_spring_boot.model.Movie;
import com.ra.base_spring_boot.repository.IGenreRepository;
import com.ra.base_spring_boot.services.IGenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class GenreServiceImp  implements IGenreService {
    @Autowired
    private IGenreRepository genreRepository;

    @Override
    public Genre findById(Long id) {
        return genreRepository.findById(id).orElseThrow(()->new HttpBadRequest("Genre Not Found"));
    }

    @Override
    public Genre save(GenreRequestDTO dto) {
            if( genreRepository.existsByGenreNameContaining(dto.getGenreName())){
                throw new HttpConflict("Genre Already Exists");
            }

        return genreRepository.save(Genre.builder()
                        .genreName(dto.getGenreName())
                        .isDeleted(false)
                .build());
    }

    

    @Override
    public PagedResponse<Genre> findAll(int page, String name, String sortBy, String direction) {
        Pageable pageable = PageRequest.of(page,2,
             direction.equalsIgnoreCase("asc")?
                     Sort.by(sortBy).ascending():Sort.by(sortBy).descending()
                );
        Specification<Genre> spec = Specification.where(
                (root, query, criteriaBuilder) -> {
                    if (name == null || name.isEmpty()) {
                        return criteriaBuilder.conjunction();
                    }
                    return criteriaBuilder.like(criteriaBuilder.lower(root.get("genreName")), "%" + name.toLowerCase() + "%");
                }
        );
        Specification<Genre> notDeletedSpec = (root, query, cb) ->
                cb.equal(root.get("isDeleted"), false);
            Page<Genre> genrePage =genreRepository.findAll(spec.and(notDeletedSpec),pageable);
        Pagination pagination =new Pagination(
                genrePage.getNumber(),
                genrePage.getSize(),
                genrePage.getTotalPages(),
                genrePage.getTotalElements()
        );

        return  new PagedResponse<>(genrePage.getContent(), pagination)  ;
    }

    @Override
    public Genre update(Long id ,GenreRequestDTO dto) {
        Genre foundGenre = genreRepository.findById(id).orElseThrow(()->new HttpBadRequest("Genre Not Found"));
        foundGenre.setGenreName(dto.getGenreName());

        return genreRepository.save(foundGenre);
    }

    @Override
    public void delete(Long id) {
        Genre foundGenre = genreRepository.findById(id).orElseThrow(()->new HttpBadRequest("Genre Not Found"));
        foundGenre.setDeletedAt(LocalDateTime.now());
        foundGenre.setIsDeleted(true);
        genreRepository.save(foundGenre);

    }
}
