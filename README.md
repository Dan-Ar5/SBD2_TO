# Sistema de Biblioteca Digital (SBD2)

## 👥 Equipo de Desarrollo

| Integrante | Grupo Teo | Grupo Lab | % Participación |
|------------|-----------------|-----------------|-----------------|
| **Bedregal Pérez, Daniel** | **C** | **A** | **20%** |
| **Choquecondo Aspilcueta, Daniela Mabel** | **C** | **C** | **20%** |
| **Diaz Ticona, Sebastian** | **C** | **C** | **24%** |
| **Viviano Bustamante, Adrian Uriel** | **C** | **C** | **18%** |
| **Zuñiga Villacorta, Peter Sebastian** | **C** | **C** | **18%** |
|Total|||**100%**|

---

## 📘 Contexto del Proyecto

**Nombre del proyecto:** Sistema de Biblioteca Digital

El proyecto es una solución de software diseñada bajo una **Arquitectura Cliente-Servidor (RESTful)** que desacopla la lógica de negocio (Backend Java) de la capa de presentación (Frontend React). Utilizando un patrón de acquitectura MVC

Esta arquitectura permite gestionar de forma eficiente los procesos de una biblioteca moderna: **autenticación segura**, **gestión de inventario**, **circulación de material** y **administración de usuarios**, garantizando escalabilidad y mantenimiento independiente de cada capa.

---

## 🛠 Arquitectura de Software

El sistema no es un monolito, sino que sigue una arquitectura distribuida comunicada vía HTTP/JSON:

### 1. Backend (API RESTful)
Desarrollado en **Java 17 Standard Edition** sin frameworks empresariales pesados, demostrando dominio del lenguaje y protocolo HTTP.
* **Core:** `com.library.App` maneja el servidor `HttpServer` nativo.
* **Persistencia:** JDBC puro con `PreparedStatement` para seguridad y rendimiento.
* **Estructura:** Modular por dominios (`auth`, `books`, `loans`, `users`).

### 2. Frontend (Single Page Application - SPA)
Construido con **React + TypeScript + Vite**.
* **Estilos:** TailwindCSS para diseño responsivo.
* **Estado:** Gestión de sesión y UI mediante Context API.

---

## 🔐 Módulos Implementados

### 1. Autenticación y Seguridad (`/auth`)
Núcleo de seguridad basado en **JWT (JSON Web Tokens)**.
* **Funcionalidades:** Login, Registro, Activación de cuenta por correo, Recuperación de contraseña.
* **Seguridad:** Middleware (`AuthMiddleware`) para intercepción y validación de tokens en cada petición.
* **Validación:** Sistema robusto de validaciones en cadena (`CompositeValidator`).

### 2. Gestión de Catálogo (`/books`)
Administración del inventario bibliográfico.
* **Modelos:** `Book`, `Author`, `Category`.
* **Operaciones:** CRUD completo con validación de reglas de negocio (ej. ISBN único).

### 3. Circulación y Préstamos (`/loans`)
Control del flujo de material.
* **Préstamos:** Asignación de libros a usuarios con control de fechas.
* **Sanciones:** Lógica para suspender usuarios morosos (`SuspensionController`).

### 4. Gestión de Usuarios (`/users`)
Administración de la comunidad.
* **Roles:** Sistema RBAC (Role-Based Access Control) con roles `ADMIN`, `USER`.
* **Builder:** Creación flexible de usuarios complejos.

---

## 🧱 Patrones de Diseño Utilizados

El código fuente implementa los siguientes patrones GoF y de arquitectura empresarial:

| Patrón | Tipo | Ubicación en el Código | Justificación |
|--------|------|------------------------|---------------|
| **Builder** | Creacional | `UserBuilder.java` | Facilita la creación de objetos `User` con múltiples atributos opcionales. |
| **Singleton** | Creacional | `DBConnection.java` | Asegura una única instancia del pool de conexiones a MySQL. |
| **Repository** | Estructural | `UserRepository`, `BookRepository` | Abstrae la capa de acceso a datos (DAO) de la lógica de negocio. |
| **DTO** | Arquitectónico | `LoginRequest`, `BookResponse` | Transfiere datos entre subsistemas sin exponer las entidades del dominio. |
| **Composite** | Estructural | `CompositeValidator.java` | Permite encadenar múltiples validadores como si fueran uno solo. |
| **Chain of Responsibility**| Comportamiento | `AuthMiddleware` | Procesa las peticiones HTTP en cadena para verificar seguridad antes de llegar al controlador. |

---

## 💻 Stack Tecnológico

| Componente | Tecnología |
|------------|------------|
| **Lenguaje Backend** | Java 17 (OpenJDK) |
| **Servidor HTTP** | `com.sun.net.httpserver` (Nativo) |
| **Base de Datos** | MySQL 8.0 |
| **Frontend Framework** | React 18 |
| **Lenguaje Frontend** | TypeScript |
| **Build Tool** | Maven (Backend) / Vite (Frontend) |
| **Estilos** | TailwindCSS |

---

## 🚀 Guía de Instalación

### Requisitos previos
* Java JDK 17+
* Node.js 18+
* MySQL Server

### 1. Base de Datos
Ejecutar el script `backend/src/main/resources/schema.sql` en su instancia de MySQL para crear las tablas y relaciones.

### 2. Backend
```bash
cd backend
# Configurar credenciales de BD en src/main/java/com/library/common/config/Config.java
mvn clean install
java -jar target/sbd2-1.0.jar
```

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
