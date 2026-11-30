package com.techlab.ecommerce.config;

import com.techlab.ecommerce.model.Categoria;
import com.techlab.ecommerce.model.Producto;
import com.techlab.ecommerce.model.Rol;
import com.techlab.ecommerce.model.Usuario;
import com.techlab.ecommerce.repository.CategoriaRepository;
import com.techlab.ecommerce.repository.ProductoRepository;
import com.techlab.ecommerce.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga el catalogo de TechLab (el de la pre-entrega) y dos usuarios de ejemplo si la base esta vacia. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private static final String ICONO_HTML = "/imagenes/icons8-html-5-64.png";
    private static final String ICONO_JS = "/imagenes/icons8-js-64.png";
    private static final String ICONO_REACT = "/imagenes/icons8-reaccionar-nativo-64.png";

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public DataInitializer(CategoriaRepository categoriaRepository, ProductoRepository productoRepository,
                           UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (categoriaRepository.count() == 0 && productoRepository.count() == 0) {
            Categoria inicial = categoriaRepository.save(new Categoria("Inicial", "Cursos para quienes empiezan"));
            Categoria intermedio = categoriaRepository.save(new Categoria("Intermedio", "Para seguir profundizando"));
            Categoria avanzado = categoriaRepository.save(new Categoria("Avanzado", "Cursos de nivel avanzado"));

            curso("Curso de HTML y CSS Inicial", 180000, 10, ICONO_HTML, inicial);
            curso("Curso de JavaScript Inicial", 129990, 5, ICONO_JS, inicial);
            curso("Curso de React Inicial", 110000, 15, ICONO_REACT, inicial);
            curso("Curso de HTML y CSS Intermedio", 280000, 20, ICONO_HTML, intermedio);
            curso("Curso de JavaScript Intermedio", 249990, 10, ICONO_JS, intermedio);
            curso("Curso de React Intermedio", 220000, 30, ICONO_REACT, intermedio);
            curso("Curso de HTML y CSS Avanzado", 280000, 40, ICONO_HTML, avanzado);
            curso("Curso de JavaScript Avanzado", 369990, 15, ICONO_JS, avanzado);
            curso("Curso de React Avanzado", 440000, 45, ICONO_REACT, avanzado);
            curso("Curso Full Stack Avanzado", 880000, 100, ICONO_REACT, avanzado);
            log.info("Catalogo inicial cargado: 3 categorias y 10 productos");
        }
        if (usuarioRepository.count() == 0) {
            usuarioRepository.save(new Usuario("Administrador TechLab", "admin@techlab.com", Rol.ADMIN));
            usuarioRepository.save(new Usuario("Cliente Demo", "cliente@techlab.com", Rol.CLIENTE));
            log.info("Usuarios de ejemplo cargados (admin y cliente)");
        }
    }

    private void curso(String nombre, double precio, int stock, String imagen, Categoria categoria) {
        String descripcion = nombre + " - modalidad online con proyectos practicos.";
        productoRepository.save(new Producto(nombre, descripcion, precio, stock, 5, imagen, categoria));
    }
}
