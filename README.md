# Sistema de Biblioteca Digital

## Integrantes:
- Bedregal Pérez, Daniel
- Choquecondo Aspilcueta, Daniela Mabel
- Diaz Ticona, Sebastian
- Viviano Bustamante, Adrian Uriel
- Zuñiga Villacorta, Peter Sebastian  

---

## Contexto General del Proyecto

**Nombre del proyecto:** Sistema de Biblioteca Digital  

El proyecto **Biblioteca Digital** es una aplicación web desarrollada para gestionar de forma integral los procesos de una biblioteca moderna, incluyendo el **registro de usuarios**, **préstamo y devolución de libros**, **notificaciones automáticas**, y **búsqueda avanzada en el catálogo**.  

La solución implementa **conceptos avanzados de Programación Orientada a Objetos (POO)**, **patrones de diseño** (Factory y Facade) y el **patrón arquitectónico Modelo–Vista–Controlador (MVC)**.  
Además, se incorporan elementos modernos como **multithreading, programación genérica, manejo de excepciones, y lambdas** para asegurar un desarrollo robusto, mantenible y escalable.

---

## Objetivo General

Desarrollar una **aplicación web completa** que permita la gestión digital de una biblioteca, aplicando principios de POO avanzada, arquitectura MVC y técnicas modernas de programación.  
El sistema busca optimizar las operaciones bibliotecarias y ofrecer una experiencia intuitiva, rápida y segura a los usuarios finales.

---

## Arquitectura General

El proyecto sigue una **arquitectura monolítica modular**, donde cada módulo respeta la estructura MVC (Modelo–Vista–Controlador) y se comunica mediante una **fachada central (`LibraryFacade`)** que coordina la lógica entre módulos.

**Capas principales:**
- **Frontend (React):** interfaz SPA moderna y responsiva.  
- **Backend (Java puro):** servicios RESTful usando `HttpServer` nativo.  
- **Base de datos:** MySQL con conexión vía JDBC.

---

## Módulo: Autenticación y Seguridad (`auth/`)

### Funcionalidades principales:
- Registro de usuarios con correo y contraseña.  
- Inicio de sesión con credenciales locales (**JWT**).   
- Recuperación y cambio de contraseña.  
- Cierre de sesión y manejo de tokens expirados.  
- Desactivación o suspensión de usuarios por administradores.

### Modelos principales:

| Entidad | Descripción breve |
|----------|-------------------|
| **User** | Datos del usuario (nombre, correo, contraseña cifrada, rol, estado). |
| **Role** | Define los roles del sistema (ADMIN, BIBLIOTECARIO, LECTOR). |
| **AuthToken** | Representa el token JWT emitido para sesiones activas. |

### Servicios principales:

| Servicio | Función |
|-----------|----------|
| **AuthService** | Lógica de autenticación, registro, login, logout y refresh. |
| **EmailService** | Envío de correos de confirmación y recuperación. |
| **PasswordUtil / JWTUtil** | Cifrado, validación y generación de tokens seguros. |

## Otros Módulos del Sistema

| Módulo | Descripción general |
|--------|----------------------|
| **Gestión de Usuarios** | CRUD de usuarios, roles y permisos. |
| **Catálogo de Libros** | Registro, búsqueda avanzada, carga de imágenes y categorías. |
| **Préstamos y Reservas** | Solicitud, renovación y devolución de libros. |
| **Reportes y Estadísticas** | Generación de reportes PDF/Excel y métricas de uso. |
| **Administración del Sistema** | Panel para bibliotecarios y administradores. |
| **Notificaciones** | Recordatorios automáticos por correo o interfaz. |
| **Comunicación y Comunidad** | Comentarios, reseñas y clubes de lectura virtuales. |

---

## Base de Datos

El sistema utiliza un **modelo relacional** con integridad referencial y contraseñas cifradas.  

**Tablas principales:**
- `users`  
- `roles`  
- `books`  
- `categories`  
- `loans`  
- `notifications`  
- `reviews`

---

## Tecnologías y Librerías Principales

| Componente | Tecnología | Descripción |
|-------------|-------------|--------------|
| **Frontend** | React + Vite | Interfaz web moderna y responsiva. |
| **Backend** | Java SE 17 | Implementación REST sin frameworks. |
| **Base de datos** | MySQL | Persistencia mediante JDBC. |
| **Seguridad** | JWT | Autenticación segura y moderna. |
| **Correo** | SMTP (Gmail) | Envío de notificaciones y recuperación. |
| **Pruebas** | Pruebas unitarias básicas. |
| **Control de versiones** | Git / GitHub | Gestión del repositorio y desarrollo colaborativo. |

---

## Patrones de Diseño Utilizados

| Patrón | Tipo | Aplicación |
|--------|------|------------|
| **MVC (Modelo–Vista–Controlador)** | Arquitectónico | Base de la estructura en cada módulo. |
| **Factory Method** | Creacional | Creación de materiales (Book, EBook, Magazine). |
| **Facade** | Estructural | Orquestación de módulos mediante `LibraryFacade`. |
| **Singleton** | Estructural | Conexión única a la base de datos (`DBConnection`). |
| **DAO / DTO** | Arquitectónico | Separación entre lógica de negocio y acceso a datos. |

---

## Planificación por Semanas

| Semana | Actividades principales |
|--------|--------------------------|
| **Semana 1** | Análisis y levantamiento de requerimientos. |
| **Semana 2** | Modelado de entidades y repositorios (DAO). |
| **Semana 3** | Implementación de servicios y utilidades comunes. |
| **Semana 4** | Desarrollo de controladores y endpoints REST. |
| **Semana 5** | Implementación de vistas (frontend React). |
| **Semana 6** | Pruebas, documentación y despliegue final. |

---

## Impacto Social

El **Sistema de Biblioteca Digital** busca impulsar la **digitalización educativa y el acceso equitativo a la lectura**, permitiendo a instituciones académicas, comunidades o bibliotecas locales gestionar sus recursos de forma eficiente, segura y accesible desde cualquier dispositivo.
