package com.comunidad.reportes;

public class Main {
    public static void main(String[] args) throws Exception {
        String url = env("DB_URL", "jdbc:mysql://localhost:3306/reportes_comunidad");
        String usuario = env("DB_USER", "root");
        String clave = env("DB_PASSWORD", "");
        int puerto = Integer.parseInt(env("PORT", "8080"));

        new Servidor(new AlmacenMySQL(url, usuario, clave), System.getenv("ADMIN_KEY"))
                .iniciar(puerto);
        System.out.println("Servidor listo en http://localhost:" + puerto);
    }

    private static String env(String nombre, String porDefecto) {
        String v = System.getenv(nombre);
        return v == null || v.isBlank() ? porDefecto : v;
    }
}
