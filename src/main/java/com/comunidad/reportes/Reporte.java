package com.comunidad.reportes;

/** Un reporte ambiental enviado por la comunidad. */
public record Reporte(int id, String nombre, String tipo, String ubicacion,
                      String descripcion, String estado, String fecha) {

    public String toJson() {
        return "{\"id\":" + id
                + ",\"nombre\":" + texto(nombre)
                + ",\"tipo\":" + texto(tipo)
                + ",\"ubicacion\":" + texto(ubicacion)
                + ",\"descripcion\":" + texto(descripcion)
                + ",\"estado\":" + texto(estado)
                + ",\"fecha\":" + texto(fecha) + "}";
    }

    /** Convierte un texto en una cadena JSON segura. */
    static String texto(String s) {
        StringBuilder r = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') r.append('\\').append(c);
            else if (c < 32) r.append(String.format("\\u%04x", (int) c));
            else r.append(c);
        }
        return r.append('"').toString();
    }
}
