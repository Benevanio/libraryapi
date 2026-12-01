
package bene.santos.com.br.libraryapi.repository;

import bene.santos.com.br.libraryapi.model.Autor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.EntityManager;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@Transactional
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class AutorRepositoryTest {

    @Autowired
    private AutorRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Autor criarAutor(
            String nome,
            String nacionalidade,
            LocalDate dataNascimento
    ) {
        Autor autor = new Autor();
        autor.setNome(nome);
        autor.setNacionalidade(nacionalidade);
        autor.setDataNascimento(dataNascimento);

        return autor;
    }

    // 1. SALVAR UM AUTOR
    @Test
    void salvarTest() {
        Autor autor = criarAutor(
                "Bene",
                "Brasileiro",
                LocalDate.of(1998, 1, 12)
        );

        Autor autorSalvo = repository.save(autor);

        assertNotNull(autorSalvo.getId());
        assertEquals("Bene", autorSalvo.getNome());
        assertEquals("Brasileiro", autorSalvo.getNacionalidade());
    }

    // 2. BUSCAR AUTOR PELO ID
    @Test
    void buscarPorIdTest() {
        Autor autor = repository.save(
                criarAutor(
                        "Carlos",
                        "Brasileiro",
                        LocalDate.of(1990, 5, 10)
                )
        );

        Autor autorEncontrado = repository
                .findById(autor.getId())
                .orElseThrow();

        assertEquals(autor.getId(), autorEncontrado.getId());
        assertEquals("Carlos", autorEncontrado.getNome());
    }

    // 3. BUSCAR AUTOR INEXISTENTE
    @Test
    void buscarAutorInexistenteTest() {
        UUID idInexistente = UUID.randomUUID();

        assertTrue(repository.findById(idInexistente).isEmpty());
    }

    // 4. LISTAR TODOS OS AUTORES
    @Test
    void listarAutoresTest() {
        Autor autor1 = repository.save(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12))
        );

        Autor autor2 = repository.save(
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20))
        );

        Autor autor3 = repository.save(
                criarAutor("Maria", "Brasileira", LocalDate.of(1995, 8, 15))
        );

        List<Autor> autores = repository.findAll();

        assertTrue(autores.stream().anyMatch(a ->
                a.getId().equals(autor1.getId())
        ));

        assertTrue(autores.stream().anyMatch(a ->
                a.getId().equals(autor2.getId())
        ));

        assertTrue(autores.stream().anyMatch(a ->
                a.getId().equals(autor3.getId())
        ));
    }

    // 5. ATUALIZAR UM AUTOR
    @Test
    void atualizarAutorTest() {
        Autor autor = repository.save(
                criarAutor(
                        "Bene",
                        "Brasileiro",
                        LocalDate.of(1998, 1, 12)
                )
        );

        autor.setNome("Benevanio");
        autor.setNacionalidade("Português");
        autor.setDataNascimento(LocalDate.of(1997, 1, 25));

        repository.save(autor);
        entityManager.flush();
        entityManager.clear();

        Autor autorAtualizado = repository
                .findById(autor.getId())
                .orElseThrow();

        assertEquals("Benevanio", autorAtualizado.getNome());
        assertEquals("Português", autorAtualizado.getNacionalidade());
        assertEquals(
                LocalDate.of(1997, 1, 25),
                autorAtualizado.getDataNascimento()
        );
    }

    // 6. ATUALIZAR VÁRIOS AUTORES
    @Test
    void atualizarVariosAutoresTest() {
        Autor autor1 = repository.save(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12))
        );

        Autor autor2 = repository.save(
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20))
        );

        Autor autor3 = repository.save(
                criarAutor("Maria", "Brasileira", LocalDate.of(1995, 8, 15))
        );

        // Modificando os registros
        autor1.setNome("Benevanio");
        autor1.setNacionalidade("Brasileiro");

        autor2.setNome("Carlos Silva");
        autor2.setNacionalidade("Angolano");

        autor3.setNome("Maria Oliveira");
        autor3.setNacionalidade("Portuguesa");

        // Salvando todos de uma vez
        repository.saveAll(List.of(autor1, autor2, autor3));

        entityManager.flush();
        entityManager.clear();

        // Consultando novamente no banco
        Autor atualizado1 = repository.findById(autor1.getId()).orElseThrow();
        Autor atualizado2 = repository.findById(autor2.getId()).orElseThrow();
        Autor atualizado3 = repository.findById(autor3.getId()).orElseThrow();

        assertEquals("Benevanio", atualizado1.getNome());
        assertEquals("Carlos Silva", atualizado2.getNome());
        assertEquals("Maria Oliveira", atualizado3.getNome());

        assertEquals("Brasileiro", atualizado1.getNacionalidade());
        assertEquals("Angolano", atualizado2.getNacionalidade());
        assertEquals("Portuguesa", atualizado3.getNacionalidade());
    }

    // 7. SALVAR VÁRIOS AUTORES
    @Test
    void salvarVariosAutoresTest() {
        List<Autor> autores = List.of(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12)),
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20)),
                criarAutor("Maria", "Brasileira", LocalDate.of(1995, 8, 15))
        );

        List<Autor> autoresSalvos = repository.saveAll(autores);

        assertEquals(3, autoresSalvos.size());

        assertTrue(autoresSalvos.stream().allMatch(
                autor -> autor.getId() != null
        ));
    }

    // 8. VERIFICAR EXISTÊNCIA DE AUTOR
    @Test
    void verificarExistenciaAutorTest() {
        Autor autor = repository.save(
                criarAutor(
                        "Bene",
                        "Brasileiro",
                        LocalDate.of(1998, 1, 12)
                )
        );

        assertTrue(repository.existsById(autor.getId()));
        assertFalse(repository.existsById(UUID.randomUUID()));
    }

    // 9. CONTAR AUTORES
    @Test
    void contarAutoresTest() {
        long quantidadeAntes = repository.count();

        repository.saveAll(List.of(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12)),
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20)),
                criarAutor("Maria", "Brasileira", LocalDate.of(1995, 8, 15))
        ));

        assertEquals(quantidadeAntes + 3, repository.count());
    }

    // 10. EXCLUIR UM AUTOR
    @Test
    void excluirAutorTest() {
        Autor autor = repository.save(
                criarAutor(
                        "Bene",
                        "Brasileiro",
                        LocalDate.of(1998, 1, 12)
                )
        );

        UUID id = autor.getId();

        repository.deleteById(id);

        assertFalse(repository.existsById(id));
    }

    // 11. EXCLUIR VÁRIOS AUTORES
    @Test
    void excluirVariosAutoresTest() {
        List<Autor> autores = repository.saveAll(List.of(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12)),
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20)),
                criarAutor("Maria", "Brasileira", LocalDate.of(1995, 8, 15))
        ));

        repository.deleteAll(autores);

        for (Autor autor : autores) {
            assertFalse(repository.existsById(autor.getId()));
        }
    }

    // 12. EXCLUIR TODOS OS AUTORES
    @Test
    void excluirTodosAutoresTest() {
        repository.saveAll(List.of(
                criarAutor("Bene", "Brasileiro", LocalDate.of(1998, 1, 12)),
                criarAutor("Carlos", "Português", LocalDate.of(1985, 3, 20))
        ));

        repository.deleteAll();

        assertEquals(0, repository.count());
    }
}
