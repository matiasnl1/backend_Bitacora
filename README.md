# Backend Bitacora Escolar

Backend desarrollado con Java, Spring Boot y MariaDB para la aplicacion movil Bitacora Escolar.

## Funcionalidades

- Autenticacion mediante JWT.
- Gestion de usuarios docentes y estudiantes.
- Creacion y publicacion de bitacoras.
- Seleccion y almacenamiento del curso del estudiante.
- Filtrado de bitacoras por curso.
- Gestion de registros y borradores.
- Almacenamiento de evidencias fotograficas.
- Retroalimentacion docente.
- Integracion mediante API REST con Android.

## Requisitos

- Java compatible con la version indicada en pom.xml.
- Maven.
- XAMPP con MariaDB.

## Configuracion

- Puerto del backend: 8080.
- Puerto de MariaDB: 3306.
- Base de datos: Bitacora.
- Configurar JWT_SECRET con una clave valida y segura.
- Variables opcionales: DB_USERNAME y DB_PASSWORD.

## Ejecucion

Iniciar MariaDB desde XAMPP, configurar las variables de entorno y ejecutar:

    .\mvnw.cmd spring-boot:run

## Frontend

https://github.com/pythoncru/proyecto_semestral_dsy1105
