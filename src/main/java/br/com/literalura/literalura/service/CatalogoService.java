package br.com.literalura.literalura.service;

import br.com.literalura.literalura.domain.Autor;
import br.com.literalura.literalura.domain.Livro;
import br.com.literalura.literalura.http.GutendexClient;
import br.com.literalura.literalura.http.dto.GutendexAuthorDto;
import br.com.literalura.literalura.http.dto.GutendexBookDto;
import br.com.literalura.literalura.http.dto.GutendexPageDto;
import br.com.literalura.literalura.repo.AutorRepository;
import br.com.literalura.literalura.repo.LivroRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CatalogoService {

    private final GutendexClient client;
    private final LivroRepository livroRepo;
    private final AutorRepository autorRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    public CatalogoService(GutendexClient client, LivroRepository livroRepo, AutorRepository autorRepo) {
        this.client = client;
        this.livroRepo = livroRepo;
        this.autorRepo = autorRepo;
    }

    // ========== IMPORTAÇÃO ==========

    /**
     * Busca na API pelo título, pega o PRIMEIRO resultado,
     * normaliza (1 idioma, 1 autor) e persiste.
     */
    @Transactional
    public Optional<Livro> importarPrimeiroPorTitulo(String tituloBuscado, String idiomaPreferido) throws Exception {
        JsonNode root = client.search(tituloBuscado, idiomaPreferido, 1);
        GutendexPageDto page = mapper.treeToValue(root, GutendexPageDto.class);

        if (page.results() == null || page.results().isEmpty()) {
            return Optional.empty();
        }

        GutendexBookDto b = page.results().get(0);

        // Idioma: tenta usar o preferido se existir na lista; senão, o primeiro.
        String idioma = null;
        if (b.languages() != null && !b.languages().isEmpty()) {
            idioma = (idiomaPreferido != null && !idiomaPreferido.isBlank() && b.languages().contains(idiomaPreferido))
                    ? idiomaPreferido
                    : b.languages().get(0);
        }

        // Autor: mantém só o primeiro da lista
        Autor autor = null;
        if (b.authors() != null && !b.authors().isEmpty()) {
            GutendexAuthorDto a = b.authors().get(0);
            String nome = a.name();

            autor = autorRepo.findByNomeIgnoreCase(nome).orElseGet(() -> {
                Autor novo = new Autor();
                novo.setNome(nome);
                // Ajuste de campos conforme sua entidade:
                novo.setAnoNascimento(a.birthYear());
                novo.setAnoFalecimento(a.deathYear());
                return autorRepo.save(novo);
            });
        }

        Livro livro = new Livro();
        livro.setTitulo(b.title());
        livro.setIdioma(idioma);
        livro.setDownloads(b.downloadCount());
        livro.setAutor(autor);

        return Optional.of(livroRepo.save(livro));
    }

    // ========== LISTAGENS & ESTATÍSTICAS ==========

    public List<Livro> listarTodosLivros() {
        return livroRepo.findAll();
    }

    public List<Livro> listarLivrosPorIdioma(String idioma) {
        return livroRepo.findByIdiomaIgnoreCase(idioma);
    }

    public List<Autor> listarAutores() {
        return autorRepo.findAll();
    }

    public List<Autor> listarAutoresVivosEm(int ano) {
        return autorRepo.findAutoresVivosNoAno(ano);
    }

    public long contarLivrosPorIdioma(String idioma) {
        return livroRepo.countByIdiomaIgnoreCase(idioma);
    }
}
