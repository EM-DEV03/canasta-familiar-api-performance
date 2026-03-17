package com.uniremington.canasta_familiar.service;

import com.uniremington.canasta_familiar.model.Canasta;
import com.uniremington.canasta_familiar.model.CanastaHistorial;
import com.uniremington.canasta_familiar.model.ItemCanasta;
import com.uniremington.canasta_familiar.model.TipoAccionHistorial;
import com.uniremington.canasta_familiar.repository.CanastaRepository;
import com.uniremington.canasta_familiar.repository.CanastaHistorialRepository;
import com.uniremington.canasta_familiar.repository.ItemCanastaRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CanastaService {

    public static final String CANASTA_POR_DEFECTO = "Canasta general";

    private final CanastaRepository canastaRepository;
    private final ItemCanastaRepository itemCanastaRepository;
    private final CanastaHistorialRepository canastaHistorialRepository;

    public CanastaService(CanastaRepository canastaRepository,
            ItemCanastaRepository itemCanastaRepository,
            CanastaHistorialRepository canastaHistorialRepository) {
        this.canastaRepository = canastaRepository;
        this.itemCanastaRepository = itemCanastaRepository;
        this.canastaHistorialRepository = canastaHistorialRepository;
    }

    @Transactional
    public void agregarItem(Long canastaId, ItemCanasta item) {
        validarItem(item);
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        item.setCanasta(canasta);
        ItemCanasta guardado = itemCanastaRepository.save(item);
        registrarHistorial(guardado, TipoAccionHistorial.AGREGADO);
    }

    @Transactional(readOnly = true)
    public List<ItemCanasta> obtenerItems(Long canastaId) {
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        List<ItemCanasta> items = new ArrayList<>(itemCanastaRepository.findAllByCanastaIdOrderByIdAsc(canasta.getId()));
        if (esCanastaPorDefecto(canasta)) {
            items.addAll(itemCanastaRepository.findAllByCanastaIsNullOrderByIdAsc());
        }
        return items;
    }

    @Transactional(readOnly = true)
    public double calcularTotal(Long canastaId) {
        return obtenerItems(canastaId).stream()
                .mapToDouble(ItemCanasta::calcularSubtotal)
                .sum();
    }

    @Transactional(readOnly = true)
    public double calcularPromedio(Long canastaId) {
        return obtenerItems(canastaId).stream()
                .mapToDouble(ItemCanasta::getPrecio)
                .average()
                .orElse(0);
    }

    @Transactional(readOnly = true)
    public List<ItemCanasta> obtenerProductosMasCostosos(Long canastaId) {
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        if (esCanastaPorDefecto(canasta)) {
            List<ItemCanasta> union = new ArrayList<>(itemCanastaRepository.findTop3ByCanastaIdOrderByPrecioDesc(canasta.getId()));
            union.addAll(itemCanastaRepository.findTop3ByCanastaIsNullOrderByPrecioDesc());
            union.sort((a, b) -> Double.compare(b.getPrecio(), a.getPrecio()));
            return union.size() > 3 ? union.subList(0, 3) : union;
        }
        return itemCanastaRepository.findTop3ByCanastaIdOrderByPrecioDesc(canasta.getId());
    }

    @Transactional
    public void limpiarCanasta(Long canastaId) {
        List<ItemCanasta> items = obtenerItems(canastaId);
        items.forEach(item -> registrarHistorial(item, TipoAccionHistorial.LIMPIEZA));
        itemCanastaRepository.deleteAll(items);
    }

    @Transactional(readOnly = true)
    public int obtenerCantidadItems(Long canastaId) {
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        if (esCanastaPorDefecto(canasta)) {
            return (int) (itemCanastaRepository.countByCanastaId(canasta.getId()) + itemCanastaRepository.countByCanastaIsNull());
        }
        return (int) itemCanastaRepository.countByCanastaId(canasta.getId());
    }

    @Transactional
    public void eliminarItem(Long canastaId, Long id) {
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        ItemCanasta item = itemCanastaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe un producto con id " + id));

        if (!perteneceALaCanastaSeleccionada(canasta, item)) {
            throw new IllegalArgumentException("El producto no pertenece a la canasta seleccionada");
        }

        registrarHistorial(item, TipoAccionHistorial.ELIMINADO);
        itemCanastaRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<CanastaHistorial> obtenerHistorial(Long canastaId) {
        Canasta canasta = obtenerCanastaPorIdInterno(canastaId);
        return canastaHistorialRepository.findAllByCanastaIdOrderByFechaEventoDescIdDesc(canasta.getId());
    }

    @Transactional(readOnly = true)
    public List<Canasta> obtenerCanastas() {
        return canastaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Canasta obtenerCanastaPorId(Long canastaId) {
        return obtenerCanastaPorIdInterno(canastaId);
    }

    @Transactional
    public Canasta obtenerOCrearCanasta(String nombreCanasta) {
        String nombreNormalizado = normalizarNombreCanasta(nombreCanasta);
        return canastaRepository.findByNombreIgnoreCase(nombreNormalizado)
                .orElseGet(() -> canastaRepository.save(new Canasta(nombreNormalizado)));
    }

    @Transactional
    public void agregarItem(ItemCanasta item) {
        agregarItem(null, item);
    }

    @Transactional(readOnly = true)
    public List<ItemCanasta> obtenerItems() {
        return obtenerItems(null);
    }

    @Transactional(readOnly = true)
    public double calcularTotal() {
        return calcularTotal(null);
    }

    @Transactional(readOnly = true)
    public double calcularPromedio() {
        return calcularPromedio(null);
    }

    @Transactional(readOnly = true)
    public List<ItemCanasta> obtenerProductosMasCostosos() {
        return obtenerProductosMasCostosos(null);
    }

    @Transactional
    public void limpiarCanasta() {
        limpiarCanasta(null);
    }

    @Transactional(readOnly = true)
    public int obtenerCantidadItems() {
        return obtenerCantidadItems(null);
    }

    @Transactional
    public void eliminarItem(Long id) {
        eliminarItem(null, id);
    }

    @Transactional(readOnly = true)
    public List<CanastaHistorial> obtenerHistorial() {
        return obtenerHistorial(null);
    }

    @PostConstruct
    @Transactional
    public void inicializarCanastaPorDefecto() {
        Canasta canastaPorDefecto = canastaRepository.findByNombreIgnoreCase(CANASTA_POR_DEFECTO)
                .orElseGet(() -> canastaRepository.save(new Canasta(CANASTA_POR_DEFECTO)));
        List<ItemCanasta> itemsSinCanasta = itemCanastaRepository.findAllByCanastaIsNullOrderByIdAsc();
        if (itemsSinCanasta.isEmpty()) {
            migrarHistorialSinCanasta(canastaPorDefecto);
            return;
        }
        itemsSinCanasta.forEach(item -> item.setCanasta(canastaPorDefecto));
        itemCanastaRepository.saveAll(itemsSinCanasta);
        migrarHistorialSinCanasta(canastaPorDefecto);
    }

    private void registrarHistorial(ItemCanasta item, TipoAccionHistorial accion) {
        if (item.getCanasta() == null) {
            item.setCanasta(obtenerOCrearCanasta(CANASTA_POR_DEFECTO));
        }
        canastaHistorialRepository.save(new CanastaHistorial(item, accion));
    }

    private void validarItem(ItemCanasta item) {
        if (item == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }

        if (item.getNombre() == null || item.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacio");
        }

        item.setNombre(item.getNombre().trim());

        if (item.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero");
        }

        if (item.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
    }

    private Canasta obtenerCanastaPorIdInterno(Long canastaId) {
        if (canastaId == null) {
            return canastaRepository.findByNombreIgnoreCase(CANASTA_POR_DEFECTO)
                    .orElseThrow(() -> new IllegalStateException("No existe la canasta por defecto"));
        }
        return canastaRepository.findById(canastaId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la canasta con id " + canastaId));
    }

    private boolean esCanastaPorDefecto(Canasta canasta) {
        return canasta != null
                && canasta.getNombre() != null
                && CANASTA_POR_DEFECTO.toLowerCase(Locale.ROOT).equals(canasta.getNombre().toLowerCase(Locale.ROOT));
    }

    private boolean perteneceALaCanastaSeleccionada(Canasta canasta, ItemCanasta item) {
        if (item.getCanasta() == null) {
            return esCanastaPorDefecto(canasta);
        }
        return item.getCanasta().getId().equals(canasta.getId());
    }

    private String normalizarNombreCanasta(String nombreCanasta) {
        if (nombreCanasta == null || nombreCanasta.trim().isEmpty()) {
            return CANASTA_POR_DEFECTO;
        }
        return nombreCanasta.trim().replaceAll("\\s+", " ");
    }

    private void migrarHistorialSinCanasta(Canasta canastaPorDefecto) {
        List<CanastaHistorial> historialSinCanasta = canastaHistorialRepository.findAllByCanastaIdIsNullOrderByIdAsc();
        if (historialSinCanasta.isEmpty()) {
            return;
        }
        historialSinCanasta.forEach(registro -> {
            registro.setCanastaId(canastaPorDefecto.getId());
            registro.setNombreCanasta(canastaPorDefecto.getNombre());
        });
        canastaHistorialRepository.saveAll(historialSinCanasta);
    }
}
