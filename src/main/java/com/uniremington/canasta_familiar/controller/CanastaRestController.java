package com.uniremington.canasta_familiar.controller;

import com.uniremington.canasta_familiar.model.Canasta;
import com.uniremington.canasta_familiar.model.CanastaHistorial;
import com.uniremington.canasta_familiar.model.ItemCanasta;
import com.uniremington.canasta_familiar.service.CanastaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/canasta")
public class CanastaRestController {

    private final CanastaService canastaService;

    public CanastaRestController(CanastaService canastaService) {
        this.canastaService = canastaService;
    }

    @GetMapping("/canastas")
    public ResponseEntity<List<Canasta>> obtenerCanastas() {
        return ResponseEntity.ok(canastaService.obtenerCanastas());
    }

    @PostMapping("/canastas")
    public ResponseEntity<Canasta> crearOSeleccionarCanasta(
            @RequestParam(name = "nombreCanasta", defaultValue = "") String nombreCanasta) {
        return ResponseEntity.ok(canastaService.obtenerOCrearCanasta(nombreCanasta));
    }

    @GetMapping("/items")
    public ResponseEntity<List<ItemCanasta>> obtenerItems(
            @RequestParam(name = "canastaId", required = false) Long canastaId) {
        Canasta canasta = canastaService.obtenerCanastaPorId(canastaId);
        return ResponseEntity.ok(canastaService.obtenerItems(canasta.getId()));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> eliminarItem(@PathVariable Long id,
            @RequestParam(name = "canastaId", required = false) Long canastaId) {
        Canasta canasta = canastaService.obtenerCanastaPorId(canastaId);
        canastaService.eliminarItem(canasta.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/historial")
    public ResponseEntity<List<CanastaHistorial>> obtenerHistorial(
            @RequestParam(name = "canastaId", required = false) Long canastaId) {
        Canasta canasta = canastaService.obtenerCanastaPorId(canastaId);
        return ResponseEntity.ok(canastaService.obtenerHistorial(canasta.getId()));
    }

    @GetMapping("/resumen")
    public ResponseEntity<Map<String, Object>> obtenerResumen(
            @RequestParam(name = "canastaId", required = false) Long canastaId) {
        Canasta canasta = canastaService.obtenerCanastaPorId(canastaId);
        Map<String, Object> resumen = new HashMap<>();
        resumen.put("canasta", canasta);
        resumen.put("items", canastaService.obtenerItems(canasta.getId()));
        resumen.put("cantidadItems", canastaService.obtenerCantidadItems(canasta.getId()));
        resumen.put("total", canastaService.calcularTotal(canasta.getId()));
        resumen.put("promedio", canastaService.calcularPromedio(canasta.getId()));
        resumen.put("productosMasCostosos", canastaService.obtenerProductosMasCostosos(canasta.getId()));
        return ResponseEntity.ok(resumen);
    }
}
