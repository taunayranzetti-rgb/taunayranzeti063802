package com.taunay.repository;

import com.taunay.model.Album;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    Page<Album> findByArtistaId(Long artistaId, Pageable pageable);

    @Query("SELECT a FROM Album a LEFT JOIN FETCH a.imagens WHERE a.id = :id")
    Optional<Album> findByIdWithImagens(@Param("id") Long id);

    @Query("SELECT COUNT(a) FROM Album a WHERE a.artista.id = :artistaId")
    Long countByArtistaId(@Param("artistaId") Long artistaId);
}
