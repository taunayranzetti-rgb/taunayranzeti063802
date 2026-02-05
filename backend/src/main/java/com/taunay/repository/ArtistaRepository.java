package com.taunay.repository;

import com.taunay.model.Artista;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ArtistaRepository extends JpaRepository<Artista, Long> {

    Page<Artista> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    @Query("SELECT a FROM Artista a LEFT JOIN FETCH a.albuns WHERE a.id = :id")
    Artista findByIdWithAlbuns(@Param("id") Long id);
}
