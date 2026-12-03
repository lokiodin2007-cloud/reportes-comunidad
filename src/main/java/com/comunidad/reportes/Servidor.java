package com.comunidad.reportes;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Servidor web: entrega la página y atiende la API de reportes. */
public class Servidor {
    private static final Set<String> TIPOS =
            Set.of("BASURA", "AGUA", "AIRE", "RUIDO", "DEFORESTACION", "OTRO");
    private static final Set<String> ESTADOS = Set.of("PENDIENTE", "EN_PROCESO", "RESUELTO");
    private static final int MAXIMO_BYTES = 20_000;

    private final Almacen almacen;
    private final String claveAdmin;

    public Servidor(Almacen almacen, String claveAdmin) {
        this.almacen = almacen;
        this.claveAdmin = claveAdmin;
    }

    public HttpServer iniciar(int puerto) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", puerto), 0);
        s.createContext("/api/reportes", this::api);
        s.createContext("/", this::paginas);
        s.start();
        return s;
    }

    private void api(HttpExchange x) throws IOException {
        try {
            String metodo = x.getRequestMethod();
            String ruta = x.getRequestURI().getPath();

            if (ruta.equals("/api/reportes") && metodo.equals("GET")) {
                String json = almacen.listar().stream()
                        .map(Reporte::toJson)
                        .collect(Collectors.joining(",", "[", "]"));
                responder(x, 200, "application/json", json);
            } else if (ruta.equals("/api/reportes") && metodo.equals("POST")) {
                crear(x);
            } else if (ruta.equals("/api/reportes/estado") && metodo.equals("POST")) {
                cambiarEstado(x);
            } else {
                mensaje(x, 404, "Ruta no encontrada");
            }
        } catch (IllegalArgumentException e) {
            mensaje(x, 400, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            mensaje(x, 500, "Error del servidor. Revise la conexión con MySQL.");
        }
    }

    private void crear(HttpExchange x) throws Exception {
        Map<String, String> f = leerFormulario(x);
        String nombre = campo(f, "nombre", 100);
        String tipo = campo(f, "tipo", 20);
        String ubicacion = campo(f, "ubicacion", 200);
        String descripcion = campo(f, "descripcion", 1000);
        if (!TIPOS.contains(tipo)) throw new IllegalArgumentException("Tipo no válido");

        almacen.crear(nombre, tipo, ubicacion, descripcion);
        mensaje(x, 201, "Reporte guardado");
    }

    private void cambiarEstado(HttpExchange x) throws Exception {
        Map<String, String> f = leerFormulario(x);
        if (claveAdmin == null || claveAdmin.isBlank() || !claveAdmin.equals(f.get("clave"))) {
            mensaje(x, 403, "Clave de administrador incorrecta");
            return;
        }
        int id = Integer.parseInt(campo(f, "id", 10));
        String estado = campo(f, "estado", 20);
        if (!ESTADOS.contains(estado)) throw new IllegalArgumentException("Estado no válido");

        if (almacen.cambiarEstado(id, estado)) mensaje(x, 200, "Estado actualizado");
        else mensaje(x, 404, "Reporte no encontrado");
    }

    private static String campo(Map<String, String> f, String nombre, int maximo) {
        String v = f.getOrDefault(nombre, "").trim();
        if (v.isEmpty()) throw new IllegalArgumentException("Falta el campo: " + nombre);
        if (v.length() > maximo) throw new IllegalArgumentException("Campo muy largo: " + nombre);
        return v;
    }

    private static Map<String, String> leerFormulario(HttpExchange x) throws IOException {
        byte[] datos = x.getRequestBody().readNBytes(MAXIMO_BYTES + 1);
        if (datos.length > MAXIMO_BYTES) throw new IllegalArgumentException("Datos demasiado grandes");
        Map<String, String> m = new HashMap<>();
        for (String par : new String(datos, StandardCharsets.UTF_8).split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2) {
                m.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return m;
    }

    private void paginas(HttpExchange x) throws IOException {
        // Lista fija de archivos: evita que se lean otros archivos del equipo.
        switch (x.getRequestURI().getPath()) {
            case "/", "/index.html" -> archivo(x, "index.html", "text/html");
            case "/estilos.css" -> archivo(x, "estilos.css", "text/css");
            case "/app.js" -> archivo(x, "app.js", "text/javascript");
            default -> mensaje(x, 404, "Página no encontrada");
        }
    }

    private void archivo(HttpExchange x, String nombre, String tipo) throws IOException {
        responder(x, 200, tipo, Files.readString(Path.of("public", nombre)));
    }

    private static void mensaje(HttpExchange x, int codigo, String texto) throws IOException {
        responder(x, codigo, "application/json", "{\"mensaje\":" + Reporte.texto(texto) + "}");
    }

    private static void responder(HttpExchange x, int codigo, String tipo, String cuerpo)
            throws IOException {
        byte[] b = cuerpo.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", tipo + "; charset=utf-8");
        x.sendResponseHeaders(codigo, b.length);
        try (var salida = x.getResponseBody()) {
            salida.write(b);
        }
    }
}
