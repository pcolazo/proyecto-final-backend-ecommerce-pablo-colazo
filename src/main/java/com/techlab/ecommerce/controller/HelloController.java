package com.techlab.ecommerce.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint de prueba de la Clase 10: sirve para verificar que la aplicacion esta arriba. */
@RestController
public class HelloController {

    @GetMapping("/hello")
    public Map<String, String> hello() {
        return Map.of("mensaje", "Hola desde TechLab! La API esta funcionando.");
    }
}
