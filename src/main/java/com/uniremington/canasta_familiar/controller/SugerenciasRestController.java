package com.uniremington.canasta_familiar.controller;

import com.uniremington.canasta_familiar.dto.ProductoExterno;
import com.uniremington.canasta_familiar.service.OpenFoodFactsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SugerenciasRestController {

    private final OpenFoodFactsService openFoodFactsService;

    public SugerenciasRestController(OpenFoodFactsService openFoodFactsService) {
        this.openFoodFactsService = openFoodFactsService;
    }

    @GetMapping("/api/productos/buscar")
    public ResponseEntity<Map<String, Object>> buscarProductos(
            @RequestParam(name = "q", defaultValue = "") String termino) {
        String texto = termino == null ? "" : termino.trim();

        Map<String, Object> body = new LinkedHashMap<>();
        if (texto.length() < 3) {
            body.put("productos", Collections.emptyList());
            body.put("mensaje", "El termino debe tener al menos 3 caracteres.");
            return ResponseEntity.ok(body);
        }

        List<ProductoExterno> productos = openFoodFactsService.buscarProductos(texto);
        body.put("productos", productos);
        body.put("cantidad", productos.size());
        return ResponseEntity.ok(body);
    }

    @GetMapping("/api/sugerencias")
    public ResponseEntity<Map<String, Object>> obtenerSugerencias(
            @RequestParam(name = "q", defaultValue = "") String termino) {

        String texto = termino == null ? "" : termino.trim();

        if (texto.length() < 3) {
            Map<String, Object> vacio = new LinkedHashMap<>();
            vacio.put("sugerencias", Collections.emptyList());
            vacio.put("fuente", "SIN_BUSQUEDA");
            return ResponseEntity.ok(vacio);
        }

        try {
            OpenFoodFactsService.ResultadoSugerencias resultado =
                    openFoodFactsService.obtenerSugerenciasConFuente(texto);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("sugerencias", resultado.getSugerencias());
            body.put("fuente", resultado.getFuente());
            return ResponseEntity.ok(body);

        } catch (OpenFoodFactsService.ApiNoDisponibleException ex) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("sugerencias", Collections.emptyList());
            error.put("fuente", "API_ERROR");
            error.put("mensaje", "Open Food Facts no esta disponible en este momento.");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
        }
    }
}
