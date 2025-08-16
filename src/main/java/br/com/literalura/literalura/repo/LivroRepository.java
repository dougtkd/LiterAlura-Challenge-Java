package br.com.literalura.literalura.repo;

import br.com.literalura.literalura.domain.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    Optional<Livro> findByTituloIgnoreCase(String titulo);

    long countByIdiomaIgnoreCase(String idioma);

    List<Livro> findByIdiomaIgnoreCase(String idioma);
}
