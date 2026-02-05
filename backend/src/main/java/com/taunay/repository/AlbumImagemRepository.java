package com.taunay.repository;

import com.taunay.model.AlbumImagem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlbumImagemRepository extends JpaRepository<AlbumImagem, Long> {
    List<AlbumImagem> findByAlbumId(Long albumId);
}
