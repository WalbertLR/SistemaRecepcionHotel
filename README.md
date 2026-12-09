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

| # | Estudiantes | Rol | Matrícula |
| :---: | :--- | :--- | :---: |
| **1** | **Walbert Lorenzo** | Líder del equipo | `2026-1031` |
| **2** | **Camil Santana** | Diseñador | `2024-2443` |
| **3** | **Juan Naveo** | Analista | `2026-0123` |
| **4** | **Ashley Chalas** | Tester | `2026-0038` |
| **5** | **Juan De La Cruz** | Project Manager | `2026-1033` |
| **6** | **Luis Ernesto Vargas** | Base de datos | `2025-1071` |

---

# Sistema de Gestión Hotelera (`SistemaRecepcionHotel`)

## 1. Breve Descripción del Sistema

**Sistema de Gestión Hotelera (`SistemaRecepcionHotel`)** es una aplicación de escritorio desarrollada en **Java (Swing)** conectada a **Microsoft SQL Server** que centraliza la operación diaria de un hotel en una única interfaz modular. El sistema cubre el ciclo completo de atención al cliente y control interno: monitoreo visual de habitaciones en tiempo real, cotización y gestión de reservas sin solapamiento, directorio de huéspedes (`REGULAR` y `VIP`), operaciones de recepción (*Check-In*, *Walk-In*, consumos y *Check-Out* con facturación y recibo), seguimiento de mantenimiento/limpieza, administración de inventario/personal con control de acceso por roles (`ADMIN`, `RECEPCION`, `MANTENIMIENTO`) y generación de reportes financieros exportables a CSV.

## 2. Pantallas del Funcionamiento (Flujo Operativo)

### 2.1. Inicio de Sesión (`FrmLogin`)

Autentica al empleado mediante usuario y contraseña, mostrando su nombre y rol activo en la barra de título principal (`Sistema de Gestión Hotelera - Usuario: [Nombre] [ROL]`).

![Pantalla de Inicio de Sesión](docs/img/01_login.png)

### 2.2. Dashboard Visual de Habitaciones (`PanelDashboard`)

Cuadrícula de tarjetas codificadas por color (`DISPONIBLE`, `OCUPADA`, `RESERVADA`, `LIMPIEZA`, `MANTENIMIENTO`), filtros dinámicos por piso/estado y leyenda con conteo en tiempo real. Al hacer clic en cualquier tarjeta se despliega un diálogo con el detalle del huésped actual, reserva próxima o ticket pendiente.

![Pantalla del Dashboard de Habitaciones](docs/img/02_dashboard.png)

### 2.3. Motor de Reservas (`PanelReservas`)

Panel izquierdo de cotización que filtra habitaciones libres según rango de fechas (`AAAA-MM-DD`), calcula noches y recargos de fin de semana (+15%), y panel derecho con el historial de reservas y botón de cancelación.

![Pantalla del Motor de Reservas](docs/img/03_reservas.png)

### 2.4. Directorio de Huéspedes (`PanelHuespedes`)

Buscador por cédula o nombre, tabla de clientes y formulario inferior para registrar, actualizar o eliminar huéspedes (con confirmación; no permite borrar huéspedes que tengan reservas registradas) y asignar su categoría (`REGULAR` o `VIP`).

![Pantalla del Directorio de Huéspedes](docs/img/04_huespedes.png)

### 2.5. Recepción: Check-In, Consumos y Check-Out (`PanelRecepcion`)

Organizada en 3 pestañas operativas:
* **Check-In:** Convierte reservas pendientes en estadías activas o registra clientes sin reserva mediante el formulario modal *Walk-In*.
* **Consumos:** Permite cargar productos o servicios adicionales a cualquier estadía `ACTIVA`.
* **Check-Out:** Muestra el resumen de cuenta (hospedaje + consumos - descuento VIP), finaliza la estadía, envía la habitación a limpieza y genera el recibo descargable `.txt`.

![Pantalla de Recepción Check-In y Walk-In](docs/img/05_recepcion_checkin.png)

![Pantalla de Recepción Check-Out y Facturación](docs/img/06_recepcion_checkout.png)

### 2.6. Mantenimiento y Limpieza (`PanelMantenimiento`)

Tarjetas KPI superiores, formulario lateral para reportar averías por especialidad/zona/prioridad, pestañas de *Pendientes*, *Historial* y *Habitaciones*, panel derecho con vista previa imprimible del ticket y botón *Finalizar* que libera la habitación a `DISPONIBLE`.

![Pantalla de Mantenimiento y Reparaciones](docs/img/07_mantenimiento.png)

### 2.7. Administración e Inventario (`PanelHabitaciones`)

Gestión CRUD de habitaciones (validando formato de número, rango de piso 1–50 y precio) y gestión de empleados y roles (habilitada únicamente para `ADMIN`).

![Pantalla de Administración de Habitaciones](docs/img/08_admin_habitaciones.png)

![Pantalla de Administración de Usuarios y Roles](docs/img/09_admin_usuarios.png)

### 2.8. Reportes e Ingresos (`PanelReportes`)

Filtro por rango de fechas, 4 indicadores KPI (ingresos del período, ocupación actual, estadías finalizadas y tickets pendientes), tabla detallada de facturación y botón *Exportar* a archivo `.csv`.

![Pantalla de Reportes e Ingresos](docs/img/10_reportes.png)

### 2.9. Acerca de (`PanelAcercaDe`)

Sección informativa disponible para todos los roles desde el menú lateral. Muestra el nombre y la versión del software, una descripción breve de su propósito, un manual de usuario simplificado con los pasos de cada módulo y los créditos del equipo de desarrollo con sus matrículas.

![Pantalla Acerca de](docs/img/11_acerca_de.png)

## 3. Documentación Técnica para la Implementación

### Requisitos del Entorno

* **Lenguaje y JDK:** Java SE 17 o superior (soporte para *Text Blocks* `"""` utilizados en las consultas SQL de recepción).
* **Interfaz Gráfica:** Java Swing / AWT con Look & Feel nativo y `CardLayout` para navegación sin recarga de ventanas.
* **Motor de Base de Datos:** Microsoft SQL Server (2019 o superior) con base de datos `HotelDB`.
* **Driver JDBC:** `mssql-jdbc` (`com.microsoft.sqlserver.jdbc.SQLServerDriver`).
* **IDE recomendado:** Apache NetBeans (estructura estándar de proyecto con carpetas `src/` y `nbproject/`).

### Estructura de Paquetes del Proyecto

```text
SistemaRecepcionHotel/
├── docs/
│   └── img/                                      # Capturas de pantalla del funcionamiento
└── src/
    └── com/
        └── hotel/
            └── app/
                ├── db/
                │   └── ConexionSQL.java          # Singleton de conexión JDBC a SQL Server
                ├── model/
                │   ├── Habitacion.java           # Entidad y paleta de colores por estado
                │   └── Sesion.java               # Contexto estático del usuario autenticado
                └── ui/
                    ├── FrmLogin.java             # Pantalla de autenticación
                    ├── FrmPrincipal.java         # Contenedor principal y control de roles
                    ├── PanelDashboard.java       # Mapa visual de habitaciones en tiempo real
                    ├── PanelRecepcion.java       # Check-In, Walk-In, Consumos y Check-Out
                    ├── PanelReservas.java        # Motor de reservas y disponibilidad
                    ├── PanelHuespedes.java       # CRUD y búsqueda de clientes
                    ├── PanelMantenimiento.java   # Tickets de averías y liberación de limpieza
                    ├── PanelHabitaciones.java    # Administración de habitaciones y usuarios
                    ├── PanelReportes.java        # KPIs financieros y exportación CSV
                    └── PanelAcercaDe.java        # Versión, manual de usuario y créditos
```

### Arquitectura de Base de Datos (`HotelDB`)

El sistema opera sobre 6 tablas relacionales principales en SQL Server:

| Tabla | Campos Principales | Función en el Sistema |
| :--- | :--- | :--- |
| **`Usuarios`** | `id_usuario` (PK), `nombre`, `usuario` (UNIQUE), `clave`, `rol` | Autenticación y control de permisos (`ADMIN`, `RECEPCION`, `MANTENIMIENTO`). |
| **`Habitaciones`** | `id_habitacion` (PK), `numero` (UNIQUE), `piso`, `tipo`, `precio_noche`, `estado` | Catálogo de cuartos y máquina de estados (`DISPONIBLE`, `RESERVADA`, `OCUPADA`, `LIMPIEZA`, `MANTENIMIENTO`). |
| **`Huespedes`** | `id_huesped` (PK), `documento` (UNIQUE), `nombre_completo`, `telefono`, `correo`, `categoria` | Registro de clientes y clasificación `REGULAR` / `VIP` (10% de descuento en Check-Out). |
| **`Reservas`** | `id_reserva` (PK), `id_huesped` (FK), `id_habitacion` (FK), `fecha_entrada`, `fecha_salida`, `total_hospedaje`, `estado` | Control de estadías (`PENDIENTE`, `ACTIVA`, `FINALIZADA`, `CANCELADA`). |
| **`Consumos`** | `id_consumo` (PK), `id_reserva` (FK), `descripcion`, `cantidad`, `precio_unitario` | Cargos adicionales realizados durante estadías `ACTIVA`. |
| **`Reportes`** | `id_reporte` (PK), `id_habitacion` (FK), `tipo`, `prioridad`, `descripcion`, `estado`, `fecha_creacion`, `fecha_cierre`, `observacion_cierre` | Tickets de `AVERIA` o `LIMPIEZA` (`PENDIENTE` / `RESUELTO`). |

### Pasos de Despliegue e Implementación

1. **Despliegue de Base de Datos:** Ejecutar el script DDL de creación de `HotelDB` en SQL Server Management Studio (SSMS) e insertar al menos un usuario administrador inicial en `Usuarios`.
2. **Configuración de Credenciales:** Verificar la cadena de conexión (`URL`, `USER`, `PASS`) en `com.hotel.app.db.ConexionSQL` apuntando a la instancia local o en red de SQL Server.
3. **Resolución de Dependencias:** Confirmar que el archivo `.jar` del controlador JDBC de Microsoft SQL Server esté agregado en *Libraries* dentro de las propiedades del proyecto en NetBeans.
4. **Compilación y Ejecución:** Ejecutar *Clean and Build* (`Shift + F11`) y arrancar desde la clase principal (`FrmLogin`).

## 4. Manual del Desarrollador

### Estándares y Convenciones del Código

* **Contrato de Módulos UI:** Cada módulo hereda de `JPanel`, expone un constructor sin parámetros y define un método público `public void cargarDatos()`. `FrmPrincipal` invoca `cargarDatos()` automáticamente cada vez que el usuario cambia de pestaña en el menú lateral para garantizar datos frescos.
* **Gestión de Conexión JDBC (Patrón Singleton):**
  * `ConexionSQL.getConexion()` mantiene una única instancia `Connection` compartida durante toda la sesión y valida `conexion == null || conexion.isClosed()` antes de retornarla.
  * **Regla crítica:** Nunca encerrar `Connection con = ConexionSQL.getConexion()` dentro de un bloque `try-with-resources`, ya que cerraría la conexión global para los demás módulos. Únicamente los objetos `PreparedStatement` y `ResultSet` deben declararse dentro del `try (...)`.
* **Transacciones Atómicas:** Las operaciones que modifican múltiples tablas simultáneamente (`guardarReserva`, `registrarWalkIn`, `confirmarCheckIn`, `procesarCheckOut`, `guardar` y `finalizar` en mantenimiento) desactivan el autocommit (`con.setAutoCommit(false)`), ejecutan `con.commit()` al finalizar y aplican `con.rollback()` en el bloque `catch`, restaurando `con.setAutoCommit(true)` en `finally`.
* **Seguridad SQL:** Todas las consultas con entrada de usuario utilizan consultas parametrizadas (`PreparedStatement` con `?`) para prevenir inyección SQL.

### Reglas de Negocio Implementadas

* **Control de Acceso por Rol (`FrmPrincipal` y `PanelHabitaciones`):**
  * `ADMIN`: Acceso total a todos los módulos, incluyendo creación/edición/eliminación de cuentas en *Usuarios y Roles*.
  * `RECEPCION`: Acceso operativo completo excepto el módulo *Reportes* y en modo solo lectura en *Usuarios y Roles*.
  * `MANTENIMIENTO`: Acceso restringido exclusivamente a *Dashboard* y *Mantenimiento*.
* **Tarifa Dinámica y Anti-Solapamiento (`PanelReservas`):**
  * Excluye habitaciones en estado `MANTENIMIENTO` o con reservas `PENDIENTE`/`ACTIVA` cuyas fechas se crucen (`fecha_entrada < salida AND fecha_salida > entrada`).
  * Aplica un recargo automático del **+15%** sobre el total si el día de entrada cae en `FRIDAY` o `SATURDAY`.
* **Ciclo de Vida de Habitaciones:**
  * *Check-In / Walk-In* $\rightarrow$ cambia habitación a `OCUPADA` y reserva a `ACTIVA`.
  * *Check-Out* $\rightarrow$ calcula descuento del **10%** si el huésped es `VIP`, finaliza la reserva (`FINALIZADA`), cambia la habitación a `LIMPIEZA`, crea automáticamente un ticket `LIMPIEZA` en `Reportes` y exporta un recibo `.txt`.
  * *Mantenimiento (Finalizar)* $\rightarrow$ cierra el ticket (`RESUELTO`) y devuelve la habitación de `MANTENIMIENTO` o `LIMPIEZA` a `DISPONIBLE` solo cuando no le quedan tickets `PENDIENTE`.
