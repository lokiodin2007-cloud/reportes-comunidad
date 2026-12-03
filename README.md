# Sistema Digital de Reporte de Problemas de la Comunidad

## Problemática
En muchos barrios hay acumulación de basura, contaminación del agua y del aire, ruido y tala
de árboles. Los vecinos no tienen un medio organizado para reportarlos ni para hacer seguimiento,
por lo que los problemas se repiten y tardan en atenderse.

## Objetivo
Crear una página web donde la comunidad registre problemas ambientales y consulte su estado.

## Tecnologías
- Java 17 o superior (servidor y funciones)
- MySQL 8 (base de datos)
- HTML, CSS y JavaScript (página web)
- Maven, Git y GitHub

## Funciones
- Registrar un reporte (tipo, ubicación y descripción)
- Ver los reportes y cuántos están pendientes
- Cambiar el estado: PENDIENTE, EN_PROCESO, RESUELTO (requiere clave de administrador)

## Instalación
Requisitos: JDK 17+, Maven y MySQL 8 en ejecución.

1. Crear la base de datos: abra `database/schema.sql` en MySQL Workbench y ejecútelo.
2. Definir las variables en la terminal.

   Windows (PowerShell):

       $env:DB_USER="root"
       $env:DB_PASSWORD="su_clave_de_mysql"
       $env:ADMIN_KEY="una_clave_para_administrar"

   Linux o macOS:

       export DB_USER=root
       export DB_PASSWORD=su_clave_de_mysql
       export ADMIN_KEY=una_clave_para_administrar

3. Desde la carpeta del proyecto: `mvn compile exec:java`
4. Abrir http://localhost:8080

## Cambiar el estado de un reporte
Linux o macOS:

    curl -d "id=1&estado=RESUELTO&clave=SU_CLAVE" http://localhost:8080/api/reportes/estado

Windows (PowerShell):

    curl.exe -d "id=1&estado=RESUELTO&clave=SU_CLAVE" http://localhost:8080/api/reportes/estado

## Estructura
    database/   script SQL
    public/     página web
    src/        código Java

## Limitaciones y mejoras
Funciona en el equipo local. Faltan: inicio de sesión, panel de administrador, fotos y mapa.
