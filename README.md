# 🏨 Sistema de Gestión Hotelera (`SistemaRecepcionHotel`)

Aplicación de escritorio desarrollada en **Java (Java Swing)** con **Apache NetBeans** y base de datos SQL (`HotelDB.sql`), diseñada para centralizar la operación diaria de un hotel de forma rápida, visual y organizada.

> **Institución:** Instituto Tecnológico de Las Américas (ITLA)  
> **Asignatura / Proyecto Final:** Desarrollo de Software  
> **Docente:** Jesús Quezada

---

## ✨ Características Principales

* **Navegación Centralizada (`FrmPrincipal`):** Menú lateral de acceso rápido a *Dashboard*, *Recepción (In/Out)*, *Reservas*, *Huéspedes*, *Mantenimiento*, *Habitaciones*, *Reportes* y *Cerrar Sesión*, con indicador del usuario activo y su rol.
* **Módulo de Mantenimiento y Reparaciones (`PanelMantenimiento`):**
  * **Indicadores en tiempo real:** Contadores visuales para *Pendientes*, *Prioridad Alta*, *Hab. Mantenimiento* y *Resueltos*.
  * **Registro de fallas:** Selección de habitación, especialidad (*Electricidad*, *Plomería*, entre otras), prioridad, encargado, zona y descripción, con opción para bloquear automáticamente la habitación si está libre.
  * **Control de tickets y seguimiento:** Pestañas de *Pendientes*, *Historial* y *Habitaciones* con búsqueda, panel lateral de *Detalle del Ticket* y generación de **Orden de Mantenimiento imprimible** con espacio para firma del técnico.
* **Gestión Integral del Hotel:** Módulos de administración, recepción, reservas, huéspedes, habitaciones y reportes conectados a la base de datos.

---

## 🛠️ Tecnologías y Herramientas

* **Lenguaje:** Java (JDK)
* **Interfaz Gráfica:** Java Swing
* **IDE:** Apache NetBeans
* **Base de Datos:** SQL (`HotelDB.sql` / `ConexionSQL`)
* **Control de Versiones:** Git y GitHub

---

## 📁 Estructura del Proyecto

```text
SistemaRecepcionHotel/
├── src/
│   └── com/hotel/app/
│       ├── db/          # Conexión a base de datos (ConexionSQL)
│       ├── model/       # Modelos y sesión de usuario
│       └── ui/          # Ventanas y paneles (FrmPrincipal, PanelMantenimiento, etc.)
├── lib/                 # Librerías externas del proyecto
├── nbproject/           # Configuración de Apache NetBeans
├── HotelDB.sql          # Script de base de datos del sistema
└── README.md
