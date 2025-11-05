**Acceso a la documentación completa del proyecto:**  
> [Descripción del Proyecto](https://docs.google.com/document/d/19ij2WqCIsnio1RYN_7f3QvsjbmUt_q-Lhn5WjppQTYM)

---
**Integrantes:**
- Bedregal Perez, Daniel
- Choquecondo Aspilcueta, Daniela
- Diaz Ticona, Sebastian
- Viviano Bustamante, Adrián
- Zuñiga Villacorta, Peter

---

**Contexto General del Proyecto** 
- Nombre del proyecto: Sistema de Biblioteca Digital
---
**Objetivo general:**
- Desarrollar una aplicación completa que permita la gestión digital de una biblioteca, incluyendo el préstamo de libros, registro de usuarios, recomendaciones automáticas.
El sistema debe implementar conceptos avanzados de Programación Orientada a Objetos (POO), patrones de diseño, arquitectura MVC, y componentes modernos como MultiThreads y programación genérica.
---
**Arquitectura general**
- El proyecto sigue una arquitectura monolítica
---
**Módulo: Autenticación y Seguridad (auth/)**

🔹 Funcionalidades principales

- Registro de usuarios (con correo y contraseña).
- Inicio de sesión con credenciales.
- Cierre de sesión
- Recuperación y cambio de contraseña
- Desactivación de usuarios por parte de administradores.

🔹 Modelos principales

Entidad	Descripción breve
- User	Información del usuario (nombre, correo, contraseña cifrada, rol, estado, etc.).
- Role	Define los roles del sistema (ADMIN, USER, BIBLIOTECARIO).

---

🔹 Servicios implementados / en desarrollo
- Servicio	Función
- AuthService	Lógica principal de registro, activación, login, logout, refresh.
- EmailService	Envía correos de recuperación de contraseña

---

**Flujo general de autenticación**

```
   [ Registro ]
         ↓
   Crea usuario 
  (enabled=false)
         ↓
    [ Login ]  
Valida credenciales 
         ↓
    [ Logout ]
 Cierre de sesión
```
---
Otros módulos planeados del sistema

Módulo	Descripción general

- Gestión de Usuarios	CRUD de usuarios, roles, y estados.
- Catálogo de Libros	Gestión, búsqueda y visualización de libros.
- Préstamos	Solicitud, renovación y devolución de libros.
- Reportes	Estadísticas sobre libros y usuarios activos.
- Administración	Panel de control para bibliotecarios.
- Notificaciones	Recordatorios por correo o push (préstamos, nuevos libros).

---

**Base de datos**
El diseño sigue las convenciones:
Contraseñas cifradas.

Ejemplo de entidades principales:
- users
- roles
- books
- loans
- notifications
- reviews

---
**Tecnologías y librerías principales**
- Base de datos: MySQL.
- Correo: SMTP Gmail
- Gestión de proyecto: Jira, GitHub.

---

**Patrones de diseño utilizados**
- MVC (Modelo-Vista-Controlador) → estructura base del sistema.
- Builder Pattern → creación de objetos inmutables (User, DTOs).
- Singleton → conexión a la base de datos
- DAO / DTO → separación entre la lógica y el acceso a datos.

----

**Planificación por Semanas:** 
- Semana 1: Planificación de Proyecto y levantamiento de requerimientos
- Semana 2: Implementación de los modelos, entidades, data access object (DAO) y data transferms object (DTO)
- Semana 3: Implementación de servicios
- Semana 4: Implementación de controladores
- Semana 5: Implementación de vistas (GUI)

---