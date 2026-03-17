package com.uniremington.canasta_familiar.controller;

import com.uniremington.canasta_familiar.model.Canasta;
import com.uniremington.canasta_familiar.model.ItemCanasta;
import com.uniremington.canasta_familiar.service.CanastaService;
import com.uniremington.canasta_familiar.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class CanastaController {

    private final CanastaService canastaService;
    private final PdfService pdfService;

    public CanastaController(CanastaService canastaService, PdfService pdfService) {
        this.canastaService = canastaService;
        this.pdfService = pdfService;
    }

    @GetMapping("/")
    public String mostrarFormulario(@RequestParam(name = "canastaId", required = false) Long canastaId, Model model) {
        Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
        cargarModeloPrincipal(model, canastaSeleccionada);
        return "canasta";
    }

    @PostMapping("/canastas/seleccionar")
    public String seleccionarCanasta(@RequestParam(name = "nombreCanasta", defaultValue = "") String nombreCanasta,
            RedirectAttributes redirectAttributes) {
        try {
            Canasta canasta = canastaService.obtenerOCrearCanasta(nombreCanasta);
            redirectAttributes.addFlashAttribute("mensaje",
                    "Canasta activa: " + canasta.getNombre());
            redirectAttributes.addFlashAttribute("tipoMensaje", "info");
            return "redirect:/?canastaId=" + canasta.getId();
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return "redirect:/";
        }
    }

    @PostMapping("/agregar")
    public String agregarProducto(@RequestParam(name = "canastaId", required = false) Long canastaId,
            @ModelAttribute ItemCanasta item,
            RedirectAttributes redirectAttributes) {
        try {
            Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
            canastaService.agregarItem(canastaSeleccionada.getId(), item);
            redirectAttributes.addFlashAttribute("mensaje", "Producto agregado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return redirigirAInicio(canastaSeleccionada.getId());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return redirigirAInicio(canastaId);
        }
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarProducto(@PathVariable Long id,
            @RequestParam(name = "canastaId", required = false) Long canastaId,
            RedirectAttributes redirectAttributes) {
        try {
            Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
            canastaService.eliminarItem(canastaSeleccionada.getId(), id);
            redirectAttributes.addFlashAttribute("mensaje", "Producto eliminado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "warning");
            return redirigirAInicio(canastaSeleccionada.getId());
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensaje", "Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("tipoMensaje", "danger");
            return redirigirAInicio(canastaId);
        }
    }

    @PostMapping("/resumen")
    public String mostrarResumen(@RequestParam(name = "canastaId", required = false) Long canastaId, Model model) {
        Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
        model.addAttribute("canastaSeleccionada", canastaSeleccionada);
        model.addAttribute("items", canastaService.obtenerItems(canastaSeleccionada.getId()));
        model.addAttribute("total", canastaService.calcularTotal(canastaSeleccionada.getId()));
        model.addAttribute("promedio", canastaService.calcularPromedio(canastaSeleccionada.getId()));
        model.addAttribute("productosCostosos", canastaService.obtenerProductosMasCostosos(canastaSeleccionada.getId()));
        return "resumen";
    }

    @GetMapping("/historial")
    public String mostrarHistorial(@RequestParam(name = "canastaId", required = false) Long canastaId, Model model) {
        Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
        model.addAttribute("canastaSeleccionada", canastaSeleccionada);
        model.addAttribute("historial", canastaService.obtenerHistorial(canastaSeleccionada.getId()));
        return "historial";
    }

    @PostMapping("/descargar-pdf")
    public ResponseEntity<byte[]> descargarPdf(
            @RequestParam(name = "canastaId", required = false) Long canastaId) {
        Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
        List<ItemCanasta> items = canastaService.obtenerItems(canastaSeleccionada.getId());
        double total = canastaService.calcularTotal(canastaSeleccionada.getId());
        double promedio = canastaService.calcularPromedio(canastaSeleccionada.getId());
        List<ItemCanasta> costosos = canastaService.obtenerProductosMasCostosos(canastaSeleccionada.getId());

        byte[] pdfBytes = pdfService.generarPdfResumen(items, total, promedio, costosos);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "resumen-canasta-familiar.pdf");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }

    @PostMapping("/limpiar")
    public String limpiarCanasta(@RequestParam(name = "canastaId", required = false) Long canastaId,
            RedirectAttributes redirectAttributes) {
        Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
        canastaService.limpiarCanasta(canastaSeleccionada.getId());
        redirectAttributes.addFlashAttribute("mensaje",
                "Canasta \"" + canastaSeleccionada.getNombre() + "\" limpiada exitosamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "info");
        return redirigirAInicio(canastaSeleccionada.getId());
    }

    @GetMapping("/h2-console")
    public String redirigirConsolaH2() {
        return "redirect:/h2-console/";
    }

    private void cargarModeloPrincipal(Model model, Canasta canastaSeleccionada) {
        model.addAttribute("itemCanasta", new ItemCanasta());
        model.addAttribute("canastas", canastaService.obtenerCanastas());
        model.addAttribute("canastaSeleccionada", canastaSeleccionada);
        model.addAttribute("items", canastaService.obtenerItems(canastaSeleccionada.getId()));
        model.addAttribute("total", canastaService.calcularTotal(canastaSeleccionada.getId()));
    }

    private String redirigirAInicio(Long canastaId) {
        try {
            Canasta canastaSeleccionada = canastaService.obtenerCanastaPorId(canastaId);
            return "redirect:/?canastaId=" + canastaSeleccionada.getId();
        } catch (IllegalArgumentException e) {
            Canasta canastaPorDefecto = canastaService.obtenerCanastaPorId(null);
            return "redirect:/?canastaId=" + canastaPorDefecto.getId();
        }
    }
}
