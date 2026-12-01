package bene.santos.com.br.libraryapi;

import bene.santos.com.br.libraryapi.model.Autor;
import bene.santos.com.br.libraryapi.repository.AutorRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDate;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);

    }


}
