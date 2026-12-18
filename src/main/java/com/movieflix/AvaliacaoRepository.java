package com.movieflix;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    List<Avaliacao> findByFilmeId(Long filmeId);

    @Query("select avg(a.nota) from Avaliacao a where a.filmeId = ?1")
    Double mediaPorFilme(Long filmeId);
}
