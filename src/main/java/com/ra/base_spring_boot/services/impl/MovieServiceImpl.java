package com.ra.base_spring_boot.services.impl;

import com.ra.base_spring_boot.dto.req.MoviePatchDTO;
import com.ra.base_spring_boot.dto.req.MovieRequestDTO;
import com.ra.base_spring_boot.dto.resp.MovieResponse;
import com.ra.base_spring_boot.dto.resp.PagedResponse;
import com.ra.base_spring_boot.dto.resp.Pagination;
import com.ra.base_spring_boot.exception.HttpBadRequest;
import com.ra.base_spring_boot.exception.HttpNotFound;
import com.ra.base_spring_boot.model.Genre;
import com.ra.base_spring_boot.model.Movie;
import com.ra.base_spring_boot.model.constants.MovieType;
import com.ra.base_spring_boot.repository.IGenreRepository;
import com.ra.base_spring_boot.repository.IMovieRepository;
import com.ra.base_spring_boot.services.CloudinaryService;
import com.ra.base_spring_boot.services.IMovieService;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class MovieServiceImpl implements IMovieService {
    @Autowired
    private IMovieRepository movieRepository;

    @Autowired
    private IGenreRepository genreRepository;

    @Autowired
    private CloudinaryService cloudinaryService;


    @Override
    public PagedResponse<Movie> getNowShowingMovies(int page) {
        LocalDateTime now = LocalDateTime.now();
        Pageable pageable = PageRequest.of(page, 2);
        Specification<Movie> specification = Specification.where(
                (root, query, criteriaBuilder) -> {
                 return criteriaBuilder.equal(root.get("isDeleted"), false);
                }
        );
        Page<Movie> moviePage = movieRepository.findByReleaseDateBefore(now, pageable,specification);
        Pagination pagination =new Pagination(
                moviePage.getNumber(),
                moviePage.getSize(),
                moviePage.getTotalPages(),
                moviePage.getTotalElements()
        );
        return new PagedResponse<>(moviePage.getContent(), pagination);
        }

    @Override
    public PagedResponse<Movie> getComingSoonMovies(int page ) {
        LocalDateTime now = LocalDateTime.now();
        Pageable pageable = PageRequest.of(page, 2);
        Page<Movie> moviePage = movieRepository.findByReleaseDateAfter(now, pageable);
        Pagination pagination =new Pagination(
                moviePage.getNumber(),
                moviePage.getSize(),
                moviePage.getTotalPages(),
                moviePage.getTotalElements()
        );
        return new PagedResponse<>(moviePage.getContent(), pagination);
    }

    @Override
    public MovieResponse create(MovieRequestDTO movieRequestDTO) throws IOException {

        if (movieRepository.existsByTitle(movieRequestDTO.getTitle())) {
            throw new HttpBadRequest("Movie with this title already exists");
        }
        List<Genre> genres = new ArrayList<>();
       if(movieRequestDTO.getGenreIds().size()!=0){
          genres = movieRequestDTO.getGenreIds().stream()
                   .map(id -> {
                       try {
                           return genreRepository.findById(id).orElseThrow(
                                   () -> new BadRequestException("Genre not found: " + id));
                       } catch (BadRequestException e) {
                           throw new RuntimeException(e);
                       }
                   })
                   .toList();
       }
        MultipartFile imageFile = movieRequestDTO.getImage();
        MultipartFile trailerFile = movieRequestDTO.getTrailer();

        if (!isImageFile(imageFile)) {
            throw new HttpBadRequest("Invalid image format. Only JPG, PNG allowed.");
        }
        if (!isVideoFile(trailerFile)) {
            throw new HttpBadRequest("Invalid trailer format. Only MP4, AVI allowed.");
        }

        String imageUrl = cloudinaryService.uploadFile(imageFile);
        String trailerUrl = cloudinaryService.uploadFile(trailerFile);

        Movie savedMovie= movieRepository.save(Movie.builder()
                .title(movieRequestDTO.getTitle())
                .description(movieRequestDTO.getDescription())
                .author(movieRequestDTO.getAuthor())
                .image(imageUrl)
                .trailer(trailerUrl)
                .movieType(movieRequestDTO.getMovieType())
                .duration(movieRequestDTO.getDuration())
                .releaseDate(movieRequestDTO.getReleaseDate())
                .createdAt(LocalDateTime.now())
                .genres( genres)
                        .isDeleted(false)
                .build());

        return MovieResponse.builder()
                .title(savedMovie.getTitle())
                .description(savedMovie.getDescription())
                .author(savedMovie.getAuthor())
                .image(savedMovie.getImage())
                .trailer(savedMovie.getTrailer())
                .movieType(savedMovie.getMovieType().toString())
                .duration(savedMovie.getDuration())
                .releaseDate(movieRequestDTO.getReleaseDate())
                .genres(genres)
                .build();
    }

    @Override
    public MovieResponse update(Long id ,MoviePatchDTO moviePatchDTO) throws IOException {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new HttpNotFound("Movie not found"));
        if (moviePatchDTO.getTitle() != null) {
            movie.setTitle(moviePatchDTO.getTitle());
        }
        if (moviePatchDTO.getDescription() != null) {
            movie.setDescription(moviePatchDTO.getDescription());
        }
        if (moviePatchDTO.getAuthor() != null) {
            movie.setAuthor(moviePatchDTO.getAuthor());
        }
        if (moviePatchDTO.getMovieType() != null) {
            movie.setMovieType(moviePatchDTO.getMovieType());
        }
        if (moviePatchDTO.getDuration() != null) {
            movie.setDuration(moviePatchDTO.getDuration());
        }
        if (moviePatchDTO.getReleaseDate() != null) {
            movie.setReleaseDate(moviePatchDTO.getReleaseDate());
        }
        if (moviePatchDTO.getImage() != null && !moviePatchDTO.getImage().isEmpty()) {
            if (!isImageFile(moviePatchDTO.getImage())) {
                throw new HttpNotFound("Invalid image format. Only JPG, PNG allowed.");

            } else {
                movie.setImage(cloudinaryService.uploadFile(moviePatchDTO.getImage()));
            }
        }


        if (moviePatchDTO.getTrailer() != null && !moviePatchDTO.getTrailer().isEmpty()) {
            if (!isVideoFile(moviePatchDTO.getTrailer())) {
                            throw new HttpNotFound("Invalid trailer format. Only MP4, AVI allowed.");
            } else {
                movie.setTrailer(cloudinaryService.uploadFile(moviePatchDTO.getTrailer()));
            }
        }
        if (moviePatchDTO.getGenreIds() != null) {
            List<Genre> genres = genreRepository.findAllById(moviePatchDTO.getGenreIds());
            movie.setGenres(genres);
        }
        movie.setUpdatedAt(LocalDateTime.now());
        Movie savedMovie= movieRepository.save(movie);
        return MovieResponse.builder()
                .title(savedMovie.getTitle())
                .description(savedMovie.getDescription())
                .author(savedMovie.getAuthor())
                .image(savedMovie.getImage())
                .trailer(savedMovie.getTrailer())
                .movieType(savedMovie.getMovieType().toString())
                .duration(savedMovie.getDuration())
                .releaseDate(savedMovie.getReleaseDate())
                .genres(savedMovie.getGenres())
                .build();
    }

    @Override
    public PagedResponse<MovieResponse> findAll(String search, int page, String sortBy, String direction) {
         Pageable pageable =PageRequest.of(
                 page,3,
                 direction.equalsIgnoreCase("asc") ?
                         Sort.by(sortBy).ascending():Sort.by(sortBy).descending()
         );
        Specification<Movie> notDeletedSpec = (root, query, cb) ->
                cb.equal(root.get("isDeleted"), false);

        Specification<Movie> titleSearchSpec = (root, query, cb) -> {
            if (search == null || search.isEmpty()) {
                return cb.conjunction();
            }
            return cb.like(root.get("title"), "%" + search + "%");
        };

        Specification<Movie> finalSpec = notDeletedSpec.and(titleSearchSpec);
        Page<Movie> moviePage=  movieRepository.findAll(finalSpec,pageable);
        Pagination pagination =new Pagination(
                moviePage.getNumber(),
                moviePage.getSize(),
                moviePage.getTotalPages(),
                moviePage.getTotalElements()
        );

        List<MovieResponse> moviePageDto = moviePage.map(dto ->
                MovieResponse.builder()
                        .title(dto.getTitle())
                        .description(dto.getDescription())
                        .author(dto.getAuthor())
                        .image(dto.getImage())
                        .trailer(dto.getTrailer())
                        .movieType(dto.getMovieType().toString())
                        .duration(dto.getDuration())
                        .releaseDate(dto.getReleaseDate())
                        .genres(dto.getGenres())
                        .build()
                ).stream().toList();

          return new PagedResponse<>(moviePageDto, pagination);
    }

    @Override
    public void delete(Long id) {
        Movie movieFound = movieRepository.findById(id).orElseThrow(()-> new HttpNotFound("Movie not found"));
        movieFound.setDeletedAt(LocalDateTime.now());
        movieFound.setIsDeleted(true);
        movieRepository.save(movieFound);


    }

    @Override
    public Movie findById(Long id) {


            return movieRepository.findById(id).orElseThrow(() -> new HttpNotFound("Movie with id " + id + " not found"));


    }

    private boolean isImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) return false;
        String contentType = file.getContentType();
        return contentType != null && (contentType.equals("image/jpeg") ||
                contentType.equals("image/png") ||
                contentType.equals("image/jpg"));
    }


    private boolean isVideoFile(MultipartFile file) {
        if (file == null || file.isEmpty()) return false;
        String contentType = file.getContentType();
        return contentType != null && (contentType.equals("video/mp4") ||
                contentType.equals("video/avi"));
    }
}
