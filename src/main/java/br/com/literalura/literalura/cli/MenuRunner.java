package br.com.literalura.literalura.cli;

import br.com.literalura.literalura.domain.Autor;
import br.com.literalura.literalura.domain.Livro;
import br.com.literalura.literalura.service.CatalogoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class MenuRunner implements CommandLineRunner {

    private final CatalogoService service;

    public MenuRunner(CatalogoService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Literalura ===");
            System.out.println("1) Importar livro por título");
            System.out.println("2) Listar todos os livros");
            System.out.println("3) Listar livros por idioma (ex: pt, en)");
            System.out.println("4) Listar autores");
            System.out.println("5) Quantidade de livros por idioma");
            System.out.println("6) Listar autores vivos em determinado ano");
            System.out.println("0) Sair");
            System.out.print("Opção: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1" -> {
                    System.out.print("Título a buscar: ");
                    String titulo = sc.nextLine().trim();
                    System.out.print("Idioma preferido (ex: pt/en) [ENTER para ignorar]: ");
                    String idiomaPref = sc.nextLine().trim();
                    if (idiomaPref.isBlank()) idiomaPref = null;

                    Optional<Livro> salvo = service.importarPrimeiroPorTitulo(titulo, idiomaPref);
                    if (salvo.isPresent()) {
                        Livro l = salvo.get();
                        System.out.printf("Importado: %s (%s) - autor: %s, downloads: %s%n",
                                l.getTitulo(),
                                l.getIdioma(),
                                l.getAutor() != null ? l.getAutor().getNome() : "(desconhecido)",
                                l.getDownloads());
                    } else {
                        System.out.println("Nenhum resultado encontrado para \"" + titulo + "\".");
                    }
                }
                case "2" -> {
                    List<Livro> livros = service.listarTodosLivros();
                    if (livros.isEmpty()) System.out.println("(vazio)");
                    else {
                        int i = 1;
                        for (Livro l : livros) {
                            System.out.printf("%d) %s | %s | %s | autor: %s%n",
                                    i++,
                                    l.getTitulo(),
                                    l.getIdioma(),
                                    l.getDownloads(),
                                    l.getAutor() != null ? l.getAutor().getNome() : "(desconhecido)");
                        }
                    }
                }
                case "3" -> {
                    System.out.print("Idioma (ex: pt, en): ");
                    String idioma = sc.nextLine().trim();
                    List<Livro> livros = service.listarLivrosPorIdioma(idioma);
                    if (livros.isEmpty()) System.out.println("(vazio)");
                    else livros.forEach(l ->
                            System.out.printf("- %s | downloads=%s | autor=%s%n",
                                    l.getTitulo(),
                                    l.getDownloads(),
                                    l.getAutor() != null ? l.getAutor().getNome() : "(desconhecido)")
                    );
                }
                case "4" -> {
                    List<Autor> autores = service.listarAutores();
                    if (autores.isEmpty()) System.out.println("(vazio)");
                    else autores.forEach(a ->
                            System.out.printf("- %s (nasc: %s, falec: %s)%n",
                                    a.getNome(),
                                    a.getAnoNascimento(),
                                    a.getAnoFalecimento())
                    );
                }
                case "5" -> {
                    System.out.print("Idioma para contagem (ex: pt, en): ");
                    String idioma = sc.nextLine().trim();
                    long total = service.contarLivrosPorIdioma(idioma);
                    System.out.printf("Total de livros no idioma '%s': %d%n", idioma, total);
                }
                case "6" -> {
                    System.out.print("Ano (ex: 1900): ");
                    String s = sc.nextLine().trim();
                    int ano;
                    try {
                        ano = Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        System.out.println("Ano inválido.");
                        break;
                    }
                    List<Autor> vivos = service.listarAutoresVivosEm(ano);
                    if (vivos.isEmpty()) System.out.println("Nenhum autor encontrado vivo em " + ano + ".");
                    else vivos.forEach(a ->
                            System.out.printf("- %s (nasc: %s, falec: %s)%n",
                                    a.getNome(),
                                    a.getAnoNascimento(),
                                    a.getAnoFalecimento())
                    );
                }
                case "0" -> {
                    System.out.println("Tchau!");
                    return;
                }
                default -> System.out.println("Opção inválida!");
            }
        }
    }
}
