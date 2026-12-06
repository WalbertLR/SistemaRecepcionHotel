<div align="center">

# 🏨 Sistema de Gestión Hotelera
### `SistemaRecepcionHotel` — Solución Integral de Administración y Recepción

[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Swing](https://img.shields.io/badge/GUI-Java%20Swing-007396?style=for-the-badge&logo=java&logoColor=white)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![NetBeans](https://img.shields.io/badge/IDE-Apache%20NetBeans-1B6AC6?style=for-the-badge&logo=apachenetbeanside&logoColor=white)](https://netbeans.apache.org/)
[![Database](https://img.shields.io/badge/Database-SQL%20Server-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)](https://www.microsoft.com/sql-server)
[![ITLA](https://img.shields.io/badge/Institución-ITLA-003366?style=for-the-badge)](https://itla.edu.do/)

**Proyecto Final — Desarrollo de Software**  
*Instituto Tecnológico de Las Américas (ITLA)*  
**Docente:** Prof. Jesús Quezada

</div>
 👥 Equipo de Desarrollo (ITLA)

                                                                                          | # | Estudiante | Matrícula |
                                                                                          | :---: | :--- | :---: |
                                                                                          | **1** | **Camilo Santana** | `2024-2443` |
                                                                                          | **2** | **Luis Ernesto Vargas** | `2025-1071` |
                                                                                          | **3** | **Ashley Chalas** | `2026-0038` |
                                                                                          | **4** | **Juan Naveo** | `2026-0123` |
                                                                                          | **5** | **Walbert Lorenzo** | `2026-1031` |
                                                                                          | **6** | **Juan De La Cruz** | `2026-1033` |

---

## 📖 Descripción General

**SistemaRecepcionHotel** es una aplicación de escritorio desarrollada en **Java Swing**, orientada a centralizar y agilizar las operaciones diarias de un hotel. Integra en una misma interfaz el control de habitaciones, recepción (*Check-In / Check-Out*), reservaciones, gestión de huéspedes, mantenimiento técnico, reportes y administración de usuarios según su rol.

---

## ✨ Módulos y Funcionalidades Principales

| Módulo | Descripción Funcional |
| :--- | :--- |
| 📊 **Dashboard Ejecutivo** | Panel principal con métricas clave en tiempo real sobre ocupación, ingresos y estado operativo del hotel. |
| 🛎️ **Recepción (In / Out)** | Gestión de entradas y salidas de huéspedes, asignación directa de habitaciones y control de estadías. |
| 📅 **Reservas** | Programación, consulta y administración de reservaciones futuras con validación de disponibilidad. |
| 🧑‍🤝‍🧑 **Huéspedes** | Registro completo, historial y búsqueda rápida de clientes alojados o recurrentes. |
| 🛠️ **Mantenimiento y Reparaciones** | • **KPIs en vivo:** Contadores de *Pendientes*, *Prioridad Alta*, *Hab. en Mantenimiento* y *Resueltos*.<br>• **Registro de Fallas:** Clasificación por habitación, especialidad (*Electricidad*, *Plomería*, etc.), prioridad, encargado y bloqueo automático de habitación.<br>• **Tickets Imprimibles:** Historial detallado, panel de inspección y generación de **Orden de Mantenimiento** lista para imprimir con firma del técnico. |
| 🛏️ **Habitaciones** | Inventario visual por estado (*Disponible*, *Ocupada*, *Mantenimiento*, *Limpieza*), tarifas y características. |
| 📑 **Reportes y Administración** | Generación de informes operativos y control de permisos según el rol del usuario autenticado. |

---

## 🏗️ Arquitectura del Proyecto

```text
SistemaRecepcionHotel/
├── 📂 src/
│   └── 📂 com/hotel/app/
│       ├── 📂 db/              # Conexión y gestión de consultas (ConexionSQL)
│       ├── 📂 model/           # Entidades del dominio y control de Sesión
│       └── 📂 ui/              # Interfaces gráficas (FrmPrincipal, PanelMantenimiento, etc.)
├── 📂 lib/                     # Dependencias y drivers JDBC
├── 📂 nbproject/               # Configuración del proyecto en Apache NetBeans
├── 📄 HotelDB.sql              # Script de creación y estructura de la base de datos
├── 📄 build.xml                # Script de compilación Apache Ant
└── 📄 README.md                # Documentación oficial del proyecto
