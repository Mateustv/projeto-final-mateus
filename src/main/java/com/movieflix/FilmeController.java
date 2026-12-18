package com.movieflix;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/filmes")
public class FilmeController {
    private final FilmeRepository filmes;
    private final AvaliacaoRepository avaliacoes;

    public FilmeController(FilmeRepository filmes, AvaliacaoRepository avaliacoes) {
        this.filmes = filmes;
        this.avaliacoes = avaliacoes;
    }

    @GetMapping
    public List<Filme> listar() {
        return filmes.findAll();
    }

    @PostMapping
    public ResponseEntity<Object> criar(@RequestBody Filme filme) {
        if (filme.getTitulo() == null || filme.getTitulo().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "titulo é obrigatório"));
        }
        filme.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(filmes.save(filme));
    }

    @PostMapping("/{id}/avaliacoes")
    public ResponseEntity<Object> avaliar(@PathVariable Long id, @RequestBody Avaliacao avaliacao) {
        if (!filmes.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (avaliacao.getUsuario() == null || avaliacao.getUsuario().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "usuario é obrigatório"));
        }
        if (avaliacao.getNota() == null || avaliacao.getNota() < 1 || avaliacao.getNota() > 5) {
            return ResponseEntity.badRequest().body(Map.of("erro", "nota deve estar entre 1 e 5"));
        }
        avaliacao.setId(null);
        avaliacao.setFilmeId(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(avaliacoes.save(avaliacao));
    }

    @GetMapping("/{id}/avaliacoes")
    public ResponseEntity<Object> listarAvaliacoes(@PathVariable Long id) {
        if (!filmes.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        Double media = avaliacoes.mediaPorFilme(id);
        return ResponseEntity.ok(Map.of(
                "media", media == null ? 0.0 : media,
                "avaliacoes", avaliacoes.findByFilmeId(id)));
    }
}
