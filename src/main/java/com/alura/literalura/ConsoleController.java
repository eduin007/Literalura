package com.alura.literalura;

import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Libro;
import com.alura.literalura.repository.AutorRepository;
import com.alura.literalura.repository.LibroRepository;
import com.alura.literalura.service.GutendexService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

@Component
public class ConsoleController implements CommandLineRunner {

    private final GutendexService gutendexService;
    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;

    public ConsoleController(GutendexService gutendexService, LibroRepository libroRepo, AutorRepository autorRepo) {
        this.gutendexService = gutendexService;
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
    }

    @Override
    public void run(String... args) {
        Scanner scanner = new Scanner(System.in);
        int opcion;

        do {
            System.out.println("\n=== LiterAlura ===");
            System.out.println("1. Buscar libro por título");
            System.out.println("2. Listar libros");
            System.out.println("3. Listar autores");
            System.out.println("4. Listar autores vivos en un año");
            System.out.println("5. Listar libros por idioma");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");
            opcion = scanner.nextInt();
            scanner.nextLine(); // limpiar buffer

            switch (opcion) {
                case 1:
                    System.out.print("Ingresa el título del libro: ");
                    String titulo = scanner.nextLine();
                    String resultado = gutendexService.buscarYGuardarLibro(titulo);
                    System.out.println(resultado);
                    break;

                case 2:
                    List<Libro> libros = libroRepo.findAll();
                    System.out.println("\n--- Libros Registrados ---");
                    libros.forEach(l -> System.out.println(
                            l.getTitulo() + " | Autor: " + l.getAutor().getApellido() + " " + l.getAutor().getNombre() +
                                    " | Idioma: " + l.getIdioma() + " | Descargas: " + l.getDescargas()));
                    break;

                case 3:
                    List<Autor> autores = autorRepo.findAll();
                    System.out.println("\n--- Autores Registrados ---");
                    autores.forEach(a -> System.out.println(a.getApellido() + " " + a.getNombre()));
                    break;

                case 4:
                    System.out.print("Ingresa el año: ");
                    int anio = scanner.nextInt();
                    scanner.nextLine();
                    LocalDate fecha = LocalDate.of(anio,1,1);
                    List<Autor> vivos = autorRepo.findAll().stream()
                            .filter(a -> (a.getNacimiento() != null && !a.getNacimiento().isAfter(fecha)) &&
                                    (a.getMuerte() == null || a.getMuerte().isAfter(fecha)))
                            .toList();
                    System.out.println("\n--- Autores vivos en " + anio + " ---");
                    vivos.forEach(a -> System.out.println(a.getApellido() + " " + a.getNombre()));
                    break;

                case 5:
                    System.out.print("Ingresa idioma (ES, EN, FR, PT): ");
                    String idioma = scanner.nextLine();
                    List<Libro> librosIdioma = libroRepo.findByIdioma(idioma);
                    System.out.println("\n--- Libros en idioma " + idioma + " ---");
                    librosIdioma.forEach(l -> System.out.println(l.getTitulo() + " | Autor: " +
                            l.getAutor().getApellido() + " " + l.getAutor().getNombre()));
                    break;

                case 0:
                    System.out.println("Saliendo...");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 0);

        scanner.close();
    }
}
