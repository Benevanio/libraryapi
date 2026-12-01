
package bene.santos.com.br.libraryapi.repository;

import bene.santos.com.br.libraryapi.model.Autor;
import bene.santos.com.br.libraryapi.model.Livro;
import bene.santos.com.br.libraryapi.model.GeneroLivro;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Transactional
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class LivroRepositoryTest {

    @Autowired
    private LivroRepository repository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private EntityManager entityManager;

    private Autor criarAutor() {
        Autor autor = new Autor();

        autor.setNome("Bene Santos");
        autor.setNacionalidade("Brasileiro");
        autor.setDataNascimento(LocalDate.of(1998, 1, 12));

        return autorRepository.save(autor);
    }

    private Livro criarLivro(
            String isbn,
            String titulo,
            BigDecimal preco,
            Autor autor
    ) {
        Livro livro = new Livro();

        livro.setIsbn(isbn);
        livro.setTitulo(titulo);
        livro.setDataPublicacao(LocalDate.of(2024, 5, 10));
        livro.setGenero(GeneroLivro.values()[0]);
        livro.setPreco(preco);
        livro.setAutor(autor);

        return livro;
    }

    @Test
    void salvarLivroTest() {
        Autor autor = criarAutor();

        Livro livro = criarLivro(
                "9788535902778",
                "Java para Iniciantes",
                new BigDecimal("89.90"),
                autor
        );

        Livro livroSalvo = repository.save(livro);

        assertNotNull(livroSalvo.getId());
        assertEquals("9788535902778", livroSalvo.getIsbn());
        assertEquals("Java para Iniciantes", livroSalvo.getTitulo());
        assertEquals(new BigDecimal("89.90"), livroSalvo.getPreco());
        assertEquals(autor.getId(), livroSalvo.getAutor().getId());
    }


    @Test
    void buscarLivroPorIdTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java para Iniciantes",
                        new BigDecimal("89.90"),
                        autor
                )
        );

        Livro livroEncontrado = repository
                .findById(livro.getId())
                .orElseThrow();

        assertEquals(livro.getId(), livroEncontrado.getId());
        assertEquals("Java para Iniciantes", livroEncontrado.getTitulo());
    }


    @Test
    void buscarLivroInexistenteTest() {
        UUID idInexistente = UUID.randomUUID();

        assertTrue(repository.findById(idInexistente).isEmpty());
    }

    @Test
    void listarLivrosTest() {
        Autor autor = criarAutor();

        Livro livro1 = repository.save(
                criarLivro(
                        "1111111111111",
                        "Livro Java",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        Livro livro2 = repository.save(
                criarLivro(
                        "2222222222222",
                        "Livro Spring Boot",
                        new BigDecimal("75.50"),
                        autor
                )
        );

        Livro livro3 = repository.save(
                criarLivro(
                        "3333333333333",
                        "Livro Hibernate",
                        new BigDecimal("99.90"),
                        autor
                )
        );

        List<Livro> livros = repository.findAll();

        assertTrue(livros.stream().anyMatch(
                livro -> livro.getId().equals(livro1.getId())
        ));

        assertTrue(livros.stream().anyMatch(
                livro -> livro.getId().equals(livro2.getId())
        ));

        assertTrue(livros.stream().anyMatch(
                livro -> livro.getId().equals(livro3.getId())
        ));
    }


    @Test
    void atualizarLivroTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java Básico",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        livro.setTitulo("Java Avançado");
        livro.setPreco(new BigDecimal("120.90"));
        livro.setIsbn("9788535902779");

        repository.save(livro);

        entityManager.flush();
        entityManager.clear();

        Livro livroAtualizado = repository
                .findById(livro.getId())
                .orElseThrow();

        assertEquals("Java Avançado", livroAtualizado.getTitulo());
        assertEquals("9788535902779", livroAtualizado.getIsbn());
        assertEquals(
                new BigDecimal("120.90"),
                livroAtualizado.getPreco()
        );
    }


    @Test
    void atualizarVariosLivrosTest() {
        Autor autor = criarAutor();

        Livro livro1 = repository.save(
                criarLivro(
                        "1111111111111",
                        "Java Básico",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        Livro livro2 = repository.save(
                criarLivro(
                        "2222222222222",
                        "Spring Básico",
                        new BigDecimal("60.00"),
                        autor
                )
        );

        Livro livro3 = repository.save(
                criarLivro(
                        "3333333333333",
                        "Hibernate Básico",
                        new BigDecimal("70.00"),
                        autor
                )
        );

        livro1.setTitulo("Java Avançado");
        livro1.setPreco(new BigDecimal("100.00"));

        livro2.setTitulo("Spring Avançado");
        livro2.setPreco(new BigDecimal("120.00"));

        livro3.setTitulo("Hibernate Avançado");
        livro3.setPreco(new BigDecimal("150.00"));

        repository.saveAll(List.of(livro1, livro2, livro3));

        entityManager.flush();
        entityManager.clear();

        Livro atualizado1 = repository
                .findById(livro1.getId()).orElseThrow();

        Livro atualizado2 = repository
                .findById(livro2.getId()).orElseThrow();

        Livro atualizado3 = repository
                .findById(livro3.getId()).orElseThrow();

        assertEquals("Java Avançado", atualizado1.getTitulo());
        assertEquals("Spring Avançado", atualizado2.getTitulo());
        assertEquals("Hibernate Avançado", atualizado3.getTitulo());

        assertEquals(new BigDecimal("100.00"), atualizado1.getPreco());
        assertEquals(new BigDecimal("120.00"), atualizado2.getPreco());
        assertEquals(new BigDecimal("150.00"), atualizado3.getPreco());
    }


    @Test
    void salvarVariosLivrosTest() {
        Autor autor = criarAutor();

        List<Livro> livros = List.of(
                criarLivro(
                        "1111111111111",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                ),
                criarLivro(
                        "2222222222222",
                        "Spring Boot",
                        new BigDecimal("70.00"),
                        autor
                ),
                criarLivro(
                        "3333333333333",
                        "Hibernate",
                        new BigDecimal("90.00"),
                        autor
                )
        );

        List<Livro> livrosSalvos = repository.saveAll(livros);

        assertEquals(3, livrosSalvos.size());

        assertTrue(livrosSalvos.stream().allMatch(
                livro -> livro.getId() != null
        ));
    }


    @Test
    void verificarExistenciaLivroTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        assertTrue(repository.existsById(livro.getId()));
        assertFalse(repository.existsById(UUID.randomUUID()));
    }

    @Test
    void contarLivrosTest() {
        Autor autor = criarAutor();

        long quantidadeAntes = repository.count();

        repository.saveAll(List.of(
                criarLivro(
                        "1111111111111",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                ),
                criarLivro(
                        "2222222222222",
                        "Spring",
                        new BigDecimal("70.00"),
                        autor
                ),
                criarLivro(
                        "3333333333333",
                        "Hibernate",
                        new BigDecimal("90.00"),
                        autor
                )
        ));

        assertEquals(quantidadeAntes + 3, repository.count());
    }


    @Test
    void excluirLivroTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        UUID id = livro.getId();

        repository.deleteById(id);

        assertFalse(repository.existsById(id));
    }


    @Test
    void excluirVariosLivrosTest() {
        Autor autor = criarAutor();

        List<Livro> livros = repository.saveAll(List.of(
                criarLivro(
                        "1111111111111",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                ),
                criarLivro(
                        "2222222222222",
                        "Spring",
                        new BigDecimal("70.00"),
                        autor
                ),
                criarLivro(
                        "3333333333333",
                        "Hibernate",
                        new BigDecimal("90.00"),
                        autor
                )
        ));

        repository.deleteAll(livros);

        for (Livro livro : livros) {
            assertFalse(repository.existsById(livro.getId()));
        }
    }

    @Test
    void excluirTodosLivrosTest() {
        Autor autor = criarAutor();

        repository.saveAll(List.of(
                criarLivro(
                        "1111111111111",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                ),
                criarLivro(
                        "2222222222222",
                        "Spring",
                        new BigDecimal("70.00"),
                        autor
                )
        ));

        repository.deleteAll();

        assertEquals(0, repository.count());
    }


    @Test
    void validarRelacionamentoComAutorTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java",
                        new BigDecimal("50.00"),
                        autor
                )
        );

        entityManager.flush();
        entityManager.clear();

        Livro livroEncontrado = repository
                .findById(livro.getId())
                .orElseThrow();

        assertNotNull(livroEncontrado.getAutor());
        assertEquals(
                autor.getId(),
                livroEncontrado.getAutor().getId()
        );
        assertEquals("Bene Santos", livroEncontrado.getAutor().getNome());
    }


    @Test
    void atualizarAutorDoLivroTest() {
        Autor autor1 = criarAutor();

        Autor autor2 = new Autor();
        autor2.setNome("Carlos");
        autor2.setNacionalidade("Português");
        autor2.setDataNascimento(LocalDate.of(1985, 3, 20));

        autor2 = autorRepository.save(autor2);

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java",
                        new BigDecimal("50.00"),
                        autor1
                )
        );

        livro.setAutor(autor2);

        repository.save(livro);

        entityManager.flush();
        entityManager.clear();

        Livro livroAtualizado = repository
                .findById(livro.getId())
                .orElseThrow();

        assertEquals(
                autor2.getId(),
                livroAtualizado.getAutor().getId()
        );

        assertEquals("Carlos", livroAtualizado.getAutor().getNome());
    }


    @Test
    void validarPrecoDecimalTest() {
        Autor autor = criarAutor();

        Livro livro = repository.save(
                criarLivro(
                        "9788535902778",
                        "Java",
                        new BigDecimal("123.45"),
                        autor
                )
        );

        entityManager.flush();
        entityManager.clear();

        Livro livroEncontrado = repository
                .findById(livro.getId())
                .orElseThrow();

        assertEquals(
                new BigDecimal("123.45"),
                livroEncontrado.getPreco()
        );
    }
}
