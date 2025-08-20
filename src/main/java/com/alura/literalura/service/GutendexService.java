// GutendexService.java
package com.alura.literalura.service;



import com.alura.literalura.repository.AutorRepository;

import com.alura.literalura.model.Autor;
import com.alura.literalura.model.Libro;
import com.alura.literalura.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.json.JSONArray;
import org.json.JSONObject;

@Service
public class GutendexService {

    private final LibroRepository libroRepo;
    private final AutorRepository autorRepo;
    private final RestTemplate restTemplate = new RestTemplate();

    public GutendexService(LibroRepository libroRepo, AutorRepository autorRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
    }

    public String buscarYGuardarLibro(String titulo) {
        if (libroRepo.existsByTitulo(titulo)) {
            return "El libro ya existe en la base de datos.";
        }

        String url = "https://gutendex.com/books/?search=" + titulo;
        String respuesta = restTemplate.getForObject(url, String.class);

        JSONObject json = new JSONObject(respuesta);
        JSONArray resultados = json.getJSONArray("results");

        if (resultados.isEmpty()) return "El libro no fue encontrado.";

        JSONObject primerLibro = resultados.getJSONObject(0);
        String tituloLibro = primerLibro.getString("title");
        String idioma = primerLibro.getJSONArray("languages").getString(0);
        int descargas = primerLibro.getInt("download_count");

        JSONObject autorJson = primerLibro.getJSONArray("authors").getJSONObject(0);
        String nombre = autorJson.getString("name");

        // Dividir nombre completo en apellido y nombre si se puede
        String[] partes = nombre.split(" ", 2);
        String apellido = partes[0];
        String nombreAutor = partes.length > 1 ? partes[1] : "";

        Autor autor = autorRepo.findAll().stream()
                .filter(a -> a.getNombre().equals(nombreAutor) && a.getApellido().equals(apellido))
                .findFirst()
                .orElseGet(() -> {
                    Autor a = new Autor();
                    a.setNombre(nombreAutor);
                    a.setApellido(apellido);
                    return autorRepo.save(a);
                });

        Libro libro = new Libro();
        libro.setTitulo(tituloLibro);
        libro.setIdioma(idioma);
        libro.setDescargas(descargas);
        libro.setAutor(autor);

        libroRepo.save(libro);
        return "Libro registrado: " + tituloLibro + " de " + nombre;
    }
}
