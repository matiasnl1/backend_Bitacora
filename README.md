# Backend Bitacora Escolar

# Integrantes : Darío Silva , Matias Navarrete

Backend desarrollado con Java, Spring Boot y MariaDB para la aplicacion movil Bitacora Escolar.

## Funcionalidades

* Autenticacion mediante JWT.
* Gestion de usuarios docentes y estudiantes.
* Creacion y publicacion de bitacoras.
* Seleccion y almacenamiento del curso del estudiante.
* Filtrado de bitacoras por curso.
* Gestion de registros y borradores.
* Almacenamiento de evidencias fotograficas.
* Retroalimentacion docente.
* Integracion mediante API REST con Android.

## Requisitos

* Java compatible con la version indicada en pom.xml.
* Maven.
* XAMPP con MariaDB.

## Configuracion

* Puerto del backend: 8080.
* Puerto de MariaDB: 3306.
* Base de datos: Bitacora.
* Configurar JWT\_SECRET con una clave valida y segura.
* Variables opcionales: DB\_USERNAME y DB\_PASSWORD.

## Ejecucion

## Generar Clave en PowerShell:

$bytes = New-Object byte\[] 64
$rng = \[System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
\[Convert]::ToBase64String($bytes)

# Pégala en JWT\_SECRET dentro de la configuración de ejecución del backend

(arriba a la derecha dice Current File junto al botón de play; haz clic ahí → Edit Configurations...
→ busca Environment variables
→ pon JWT\_SECRET=g9974xmxhNJsr62Ec0QEz/HsBc/9LKVY2wX6kmrVzR0laDTr2Bap2tGP7cat4uqRw1nzY30o/uySNMZY6szhEg==
→ Apply → OK).

Iniciar MariaDB desde XAMPP, configurar las variables de entorno y ejecutar:

&#x20;   .\\mvnw.cmd spring-boot:run



## Frontend

https://github.com/pythoncru/proyecto\_semestral\_dsy1105



## Solución de problemas frecuentes



### Error HTTP 500 al iniciar sesión



Verificar que la variable de entorno JWT\_SECRET esté configurada en IntelliJ IDEA con una clave segura de al menos 256 bits.



##### Puerto 8080 ocupado



Comprobar que no exista otra instancia del backend ejecutándose. Detener la ejecución anterior antes de iniciar nuevamente Spring Boot.



##### Conexión con la base de datos



Mantener MySQL iniciado desde XAMPP.



Verificar la conexión con la base de datos Bitacora.



Mantener el dialecto MariaDB configurado en application.properties.



Conexión con Android Studio



El emulador Android se comunica con el backend mediante http://10.0.2.2:8080/api.



El backend debe permanecer ejecutándose durante el uso de la aplicación móvil.

