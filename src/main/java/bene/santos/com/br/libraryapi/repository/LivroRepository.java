package bene.santos.com.br.libraryapi.repository;

import bene.santos.com.br.libraryapi.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LivroRepository  extends JpaRepository<Livro, UUID> {
}
