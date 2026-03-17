package com.uniremington.canasta_familiar.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uniremington.canasta_familiar.dto.ProductoExterno;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OpenFoodFactsService {

    private static final String[] BASE_URLS = {
            "https://world.openfoodfacts.org/cgi/search.pl",
            "https://co.openfoodfacts.org/cgi/search.pl"
    };
    private static final long CACHE_TTL_MS = 180_000L;
    private static final int CACHE_MAX_ENTRIES = 200;
    private static final int MAX_SUGERENCIAS = 10;
    private static final long ERROR_LOG_THROTTLE_MS = 30_000L;

    private static final List<String> SUGERENCIAS_LOCALES_CO = List.of(
            "Arroz Diana",
            "Arroz Roa",
            "Frijol cargamanto",
            "Lenteja",
            "Aceite de cocina",
            "Azucar",
            "Sal",
            "Cafe molido",
            "Panela",
            "Arepa de maiz",
            "Harina de maiz",
            "Huevos",
            "Leche entera",
            "Queso campesino",
            "Pechuga de pollo",
            "Carne molida",
            "Papa criolla",
            "Papa pastusa",
            "Tomate chonto",
            "Cebolla cabezona",
            "Platano",
            "Banano",
            "Yuca",
            "Avena",
            "Chocolate de mesa",
            "Atun en lata",
            "Sardinas en lata",
            "Galletas saladas",
            "Pasta espagueti",
            "Salsa de tomate"
    );

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private volatile long ultimoLogErrorMs = 0L;

    public OpenFoodFactsService() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(4_000);
        requestFactory.setReadTimeout(8_000);
        this.restTemplate = new RestTemplate(requestFactory);
    }

    public List<ProductoExterno> buscarProductos(String termino) {
        List<ProductoExterno> productos = new ArrayList<>();

        String terminoNormalizado = termino == null ? "" : termino.trim().toLowerCase(Locale.ROOT);
        if (terminoNormalizado.length() < 3) {
            return productos;
        }

        List<ProductoExterno> cacheHit = obtenerDesdeCache(terminoNormalizado);
        if (cacheHit != null) {
            return cacheHit;
        }

        Exception ultimoError = null;

        // Intento 1: filtrar por pais en la API.
        for (String baseUrl : BASE_URLS) {
            try {
                List<ProductoExterno> encontrados = consultar(baseUrl, terminoNormalizado, true, true);
                if (!encontrados.isEmpty()) {
                    guardarEnCache(terminoNormalizado, encontrados);
                    return encontrados;
                }
            } catch (Exception e) {
                ultimoError = e;
            }
        }

        // Intento 2: sin filtro en API, con validacion local por pais.
        for (String baseUrl : BASE_URLS) {
            try {
                List<ProductoExterno> encontrados = consultar(baseUrl, terminoNormalizado, false, true);
                if (!encontrados.isEmpty()) {
                    guardarEnCache(terminoNormalizado, encontrados);
                    return encontrados;
                }
            } catch (Exception e) {
                ultimoError = e;
            }
        }

        // Intento 3: sin filtro de pais, para no dejar al usuario sin resultados.
        for (String baseUrl : BASE_URLS) {
            try {
                List<ProductoExterno> encontrados = consultar(baseUrl, terminoNormalizado, false, false);
                if (!encontrados.isEmpty()) {
                    guardarEnCache(terminoNormalizado, encontrados);
                    return encontrados;
                }
            } catch (Exception e) {
                ultimoError = e;
            }
        }

        if (ultimoError != null) {
            logErrorControlado(ultimoError);
        }

        guardarEnCache(terminoNormalizado, productos);
        return productos;
    }

    private List<ProductoExterno> consultar(String baseUrl, String termino, boolean filtrarPorPaisEnApi,
            boolean exigirColombia)
            throws Exception {

        String terminoCodificado = URLEncoder.encode(termino, StandardCharsets.UTF_8);

        String url = baseUrl + "?search_terms=" + terminoCodificado
                + "&search_simple=1&json=1&page_size=10"
                + "&fields=product_name,brands,image_url,countries,countries_tags";

        if (filtrarPorPaisEnApi) {
            url += "&tagtype_0=countries&tag_contains_0=contains&tag_0=colombia";
        }

        String response = restTemplate.getForObject(url, String.class);
        if (response == null || response.isBlank()) {
            return new ArrayList<>();
        }

        JsonNode root = objectMapper.readTree(response);
        JsonNode productsNode = root.path("products");

        List<ProductoExterno> productos = new ArrayList<>();
        for (JsonNode productNode : productsNode) {
            if (exigirColombia && !esProductoDeColombia(productNode)) {
                continue;
            }

            String nombre = productNode.path("product_name").asText("").trim();
            if (nombre.isBlank()) {
                continue;
            }

            ProductoExterno producto = new ProductoExterno();
            producto.setProductName(nombre);
            producto.setBrands(productNode.path("brands").asText(""));
            producto.setImageUrl(productNode.path("image_url").asText(""));
            productos.add(producto);
        }

        return productos;
    }

    private boolean esProductoDeColombia(JsonNode productNode) {
        JsonNode countriesTags = productNode.path("countries_tags");
        if (countriesTags.isArray()) {
            for (JsonNode tagNode : countriesTags) {
                String tag = tagNode.asText("").toLowerCase(Locale.ROOT);
                if ("en:colombia".equals(tag)
                        || "es:colombia".equals(tag)
                        || tag.endsWith(":colombia")) {
                    return true;
                }
            }
        }

        String countries = productNode.path("countries").asText("").toLowerCase(Locale.ROOT);
        return countries.contains("colombia");
    }

    private List<ProductoExterno> obtenerDesdeCache(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }

        if (entry.expiraEnMs < System.currentTimeMillis()) {
            cache.remove(key);
            return null;
        }

        return new ArrayList<>(entry.productos);
    }

    private void guardarEnCache(String key, List<ProductoExterno> productos) {
        if (cache.size() >= CACHE_MAX_ENTRIES) {
            cache.clear();
        }
        cache.put(key, new CacheEntry(new ArrayList<>(productos), System.currentTimeMillis() + CACHE_TTL_MS));
    }

    public List<String> obtenerSugerencias(String termino) {
        return obtenerSugerenciasConFuente(termino).getSugerencias();
    }

    public ResultadoSugerencias obtenerSugerenciasConFuente(String termino) {
        String terminoNormalizado = termino == null ? "" : termino.trim().toLowerCase(Locale.ROOT);
        Set<String> sugerenciasUnicas = new LinkedHashSet<>();

        List<ProductoExterno> productos = buscarProductos(terminoNormalizado);
        for (ProductoExterno producto : productos) {
            String nombre = producto.getNombreCompleto();
            if (nombre != null && !nombre.isBlank()) {
                sugerenciasUnicas.add(nombre);
            }
        }

        boolean usoApi = !sugerenciasUnicas.isEmpty();
        boolean usoLocal = false;

        for (String sugerenciaLocal : obtenerSugerenciasLocales(terminoNormalizado)) {
            if (sugerenciasUnicas.size() >= MAX_SUGERENCIAS) {
                break;
            }
            if (sugerenciasUnicas.add(sugerenciaLocal)) {
                usoLocal = true;
            }
        }

        String fuente;
        if (usoApi && usoLocal) {
            fuente = "API_LOCAL";
        } else if (usoApi) {
            fuente = "API";
        } else if (usoLocal) {
            fuente = "LOCAL";
        } else {
            fuente = "SIN_RESULTADOS";
        }

        return new ResultadoSugerencias(new ArrayList<>(sugerenciasUnicas), fuente);
    }

    private List<String> obtenerSugerenciasLocales(String terminoNormalizado) {
        List<String> resultado = new ArrayList<>();
        if (terminoNormalizado.length() < 3) {
            return resultado;
        }

        for (String producto : SUGERENCIAS_LOCALES_CO) {
            if (producto.toLowerCase(Locale.ROOT).contains(terminoNormalizado)) {
                resultado.add(producto);
            }
            if (resultado.size() >= MAX_SUGERENCIAS) {
                break;
            }
        }
        return resultado;
    }

    private void logErrorControlado(Exception error) {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoLogErrorMs < ERROR_LOG_THROTTLE_MS) {
            return;
        }

        ultimoLogErrorMs = ahora;
        String mensaje = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();
        System.err.println("Open Food Facts no disponible temporalmente. Usando sugerencias locales. Detalle: " + mensaje);
    }

    public static class ResultadoSugerencias {
        private final List<String> sugerencias;
        private final String fuente;

        public ResultadoSugerencias(List<String> sugerencias, String fuente) {
            this.sugerencias = sugerencias;
            this.fuente = fuente;
        }

        public List<String> getSugerencias() {
            return sugerencias;
        }

        public String getFuente() {
            return fuente;
        }
    }

    private static class CacheEntry {
        private final List<ProductoExterno> productos;
        private final long expiraEnMs;

        private CacheEntry(List<ProductoExterno> productos, long expiraEnMs) {
            this.productos = productos;
            this.expiraEnMs = expiraEnMs;
        }
    }

    public static class ApiNoDisponibleException extends RuntimeException {
        public ApiNoDisponibleException(String message) {
            super(message);
        }

        public ApiNoDisponibleException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
