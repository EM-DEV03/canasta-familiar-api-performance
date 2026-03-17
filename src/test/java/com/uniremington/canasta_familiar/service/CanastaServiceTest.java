package com.uniremington.canasta_familiar.service;

import com.uniremington.canasta_familiar.model.Canasta;
import com.uniremington.canasta_familiar.model.CanastaHistorial;
import com.uniremington.canasta_familiar.model.ItemCanasta;
import com.uniremington.canasta_familiar.model.TipoAccionHistorial;
import com.uniremington.canasta_familiar.repository.CanastaRepository;
import com.uniremington.canasta_familiar.repository.CanastaHistorialRepository;
import com.uniremington.canasta_familiar.repository.ItemCanastaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class CanastaServiceTest {

    @Autowired
    private CanastaService canastaService;

    @Autowired
    private ItemCanastaRepository itemCanastaRepository;

    @Autowired
    private CanastaHistorialRepository canastaHistorialRepository;

    @Autowired
    private CanastaRepository canastaRepository;

    @BeforeEach
    void setUp() {
        canastaHistorialRepository.deleteAll();
        itemCanastaRepository.deleteAll();
        canastaRepository.deleteAll();
        canastaService.obtenerOCrearCanasta(CanastaService.CANASTA_POR_DEFECTO);
    }

    @Test
    @DisplayName("Agregar item valido a la canasta")
    void testAgregarItemValido() {
        canastaService.agregarItem(new ItemCanasta("Arroz", 5000, 2));
        assertEquals(1, canastaService.obtenerCantidadItems());
    }

    @Test
    @DisplayName("Calcular total correcto")
    void testCalcularTotalCorrecto() {
        canastaService.agregarItem(new ItemCanasta("Arroz", 5000, 2));
        canastaService.agregarItem(new ItemCanasta("Frijol", 3000, 1));
        double total = canastaService.calcularTotal();
        assertEquals(13000, total, 0.01);
    }

    @Test
    @DisplayName("Precio invalido lanza excepcion")
    void testPrecioInvalido() {
        ItemCanasta item = new ItemCanasta("Producto", -100, 1);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> canastaService.agregarItem(item));
        assertEquals("El precio debe ser mayor a cero", exception.getMessage());
    }

    @Test
    @DisplayName("Cantidad invalida lanza excepcion")
    void testCantidadInvalida() {
        ItemCanasta item = new ItemCanasta("Producto", 1000, -5);
        assertThrows(IllegalArgumentException.class, () -> canastaService.agregarItem(item));
    }

    @Test
    @DisplayName("Nombre vacio lanza excepcion")
    void testNombreVacio() {
        ItemCanasta item = new ItemCanasta("", 1000, 1);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> canastaService.agregarItem(item));
        assertEquals("El nombre del producto no puede estar vacio", exception.getMessage());
    }

    @Test
    @DisplayName("Calcular promedio correcto")
    void testCalcularPromedioCorrecto() {
        canastaService.agregarItem(new ItemCanasta("Producto1", 1000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto2", 2000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto3", 3000, 1));
        double promedio = canastaService.calcularPromedio();
        assertEquals(2000, promedio, 0.01);
    }

    @Test
    @DisplayName("Promedio con canasta vacia es cero")
    void testPromedioCanastaVacia() {
        double promedio = canastaService.calcularPromedio();
        assertEquals(0, promedio, 0.01);
    }

    @Test
    @DisplayName("Obtener productos mas costosos")
    void testObtenerProductosMasCostosos() {
        canastaService.agregarItem(new ItemCanasta("Producto1", 1000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto2", 5000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto3", 3000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto4", 8000, 1));

        List<ItemCanasta> costosos = canastaService.obtenerProductosMasCostosos();

        assertEquals(3, costosos.size());
        assertEquals("Producto4", costosos.get(0).getNombre());
        assertEquals("Producto2", costosos.get(1).getNombre());
        assertEquals("Producto3", costosos.get(2).getNombre());
    }

    @Test
    @DisplayName("Limpiar canasta elimina productos y registra historial")
    void testLimpiarCanasta() {
        canastaService.agregarItem(new ItemCanasta("Producto1", 1000, 1));
        canastaService.agregarItem(new ItemCanasta("Producto2", 2000, 1));

        canastaService.limpiarCanasta();

        assertEquals(0, canastaService.obtenerCantidadItems());
        assertEquals(0, canastaService.calcularTotal(), 0.01);
        assertEquals(4, canastaService.obtenerHistorial().size());
    }

    @Test
    @DisplayName("Eliminar item por id mantiene historial")
    void testEliminarItem() {
        canastaService.agregarItem(new ItemCanasta("Leche", 4500, 2));
        ItemCanasta guardado = canastaService.obtenerItems().get(0);

        canastaService.eliminarItem(guardado.getId());

        assertEquals(0, canastaService.obtenerCantidadItems());
        List<CanastaHistorial> historial = canastaService.obtenerHistorial();
        assertEquals(2, historial.size());
        assertEquals(TipoAccionHistorial.ELIMINADO, historial.get(0).getAccion());
    }

    @Test
    @DisplayName("Canastas por persona/familia no mezclan productos")
    void testCanastasSeparadas() {
        Canasta familiaLopez = canastaService.obtenerOCrearCanasta("Familia Lopez");
        Canasta familiaPerez = canastaService.obtenerOCrearCanasta("Familia Perez");

        canastaService.agregarItem(familiaLopez.getId(), new ItemCanasta("Arroz", 5000, 1));
        canastaService.agregarItem(familiaPerez.getId(), new ItemCanasta("Leche", 4000, 2));

        assertEquals(1, canastaService.obtenerItems(familiaLopez.getId()).size());
        assertEquals(1, canastaService.obtenerItems(familiaPerez.getId()).size());
        assertEquals(5000, canastaService.calcularTotal(familiaLopez.getId()), 0.01);
        assertEquals(8000, canastaService.calcularTotal(familiaPerez.getId()), 0.01);
    }
}
