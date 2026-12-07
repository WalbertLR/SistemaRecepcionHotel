# Sistema de Gestión Hotelera (`SistemaRecepcionHotel`)

## 1. Breve Descripción del Sistema

**Sistema de Gestión Hotelera (`SistemaRecepcionHotel`)** es una aplicación de escritorio desarrollada en **Java (Swing)** conectada a **Microsoft SQL Server** que centraliza la operación diaria de un hotel en una única interfaz modular. El sistema cubre el ciclo completo de atención al cliente y control interno: monitoreo visual de habitaciones en tiempo real, cotización y gestión de reservas sin solapamiento, directorio de huéspedes (`REGULAR` y `VIP`), operaciones de recepción (*Check-In*, *Walk-In*, consumos y *Check-Out* con facturación y recibo), seguimiento de mantenimiento/limpieza, administración de inventario/personal con control de acceso por roles (`ADMIN`, `RECEPCION`, `MANTENIMIENTO`) y generación de reportes financieros exportables a CSV.

---

## 2. Documentación Técnica para la Implementación

### Requisitos del Entorno
* **Lenguaje y JDK:** Java SE 17 o superior (soporte para *Text Blocks* `"""` utilizados en las consultas SQL de recepción).
* **Interfaz Gráfica:** Java Swing / AWT con Look & Feel nativo y `CardLayout` para navegación sin recarga de ventanas.
* **Motor de Base de Datos:** Microsoft SQL Server (2019 o superior) con base de datos `HotelDB`.
* **Driver JDBC:** `mssql-jdbc` (`com.microsoft.sqlserver.jdbc.SQLServerDriver`).
* **IDE recomendado:** Apache NetBeans (estructura estándar de proyecto con carpetas `src/` y `nbproject/`).

### Estructura de Paquetes del Proyecto
```text
SistemaRecepcionHotel/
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
                    └── PanelReportes.java        # KPIs financieros y exportación CSV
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

---

## 3. Manual del Desarrollador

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

---

## 4. Pantallas del Funcionamiento (Flujo Operativo)

> **Nota:** Inserte en cada apartado las capturas de pantalla reales del sistema en ejecución.

### 4.1. Inicio de Sesión (`FrmLogin`)
* **Función:** Autentica al empleado mediante usuario y contraseña, mostrando su nombre y rol activo en la barra de título principal (`Sistema de Gestión Hotelera - Usuario: [Nombre] [ROL]`).
* **Captura sugerida:** Ventana de login con credenciales ingresadas.

### 4.2. Dashboard Visual de Habitaciones (`PanelDashboard`)
* **Función:** Cuadrícula de tarjetas codificadas por color (`DISPONIBLE`, `OCUPADA`, `RESERVADA`, `LIMPIEZA`, `MANTENIMIENTO`), filtros dinámicos por piso/estado y leyenda con conteo en tiempo real. Al hacer clic en cualquier tarjeta se despliega un diálogo con el detalle del huésped actual, reserva próxima o ticket pendiente.
* **Captura sugerida:** Vista general del Dashboard mostrando habitaciones en distintos estados y el cuadro emergente de detalle al hacer clic en una tarjeta.

### 4.3. Motor de Reservas (`PanelReservas`)
* **Función:** Panel izquierdo de cotización que filtra habitaciones libres según rango de fechas (`AAAA-MM-DD`), calcula noches y recargos de fin de semana, y panel derecho con el historial de reservas y botón de cancelación.
* **Captura sugerida:** Formulario con fechas seleccionadas, cotización calculada y tabla de reservas registradas.

### 4.4. Directorio de Huéspedes (`PanelHuespedes`)
* **Función:** Buscador por cédula o nombre, tabla de clientes y formulario inferior para registrar o actualizar datos de contacto y categoría (`REGULAR` o `VIP`).
* **Captura sugerida:** Tabla de huéspedes con un registro seleccionado cargado en el formulario inferior.

### 4.5. Recepción: Check-In, Consumos y Check-Out (`PanelRecepcion`)
* **Función:** Organizada en 3 pestañas:
  * **Check-In:** Convierte reservas pendientes en estadías activas o registra clientes sin reserva mediante el formulario modal *Walk-In*.
  * **Consumos:** Permite cargar productos o servicios adicionales a cualquier estadía `ACTIVA`.
  * **Check-Out:** Muestra el resumen de cuenta (hospedaje + consumos - descuento VIP), finaliza la estadía, envía la habitación a limpieza y genera el recibo descargable.
* **Captura sugerida:** Resumen de cuenta de Check-Out y recibo `.txt` generado.

### 4.6. Mantenimiento y Limpieza (`PanelMantenimiento`)
* **Función:** Tarjetas KPI superiores, formulario lateral para reportar averías por especialidad/zona/prioridad, pestañas de *Pendientes*, *Historial* y *Habitaciones*, panel derecho con vista previa imprimible del ticket y botón *Finalizar* que libera la habitación a `DISPONIBLE`.
* **Captura sugerida:** Pestaña de pendientes con un ticket seleccionado y su orden de trabajo visible a la derecha.

### 4.7. Administración e Inventario (`PanelHabitaciones`)
* **Función:** Gestión CRUD de habitaciones (validando formato de número, rango de piso 1–50 y precio) y gestión de empleados y roles (habilitada únicamente para `ADMIN`).
* **Captura sugerida:** Pestaña de inventario de habitaciones y pestaña de usuarios/roles.

### 4.8. Reportes e Ingresos (`PanelReportes`)
* **Función:** Filtro por rango de fechas, 4 indicadores KPI (ingresos del período, ocupación actual, estadías finalizadas y tickets pendientes), tabla detallada de facturación y botón *Exportar* a archivo `.csv`.
* **Captura sugerida:** Pantalla de reportes con datos filtrados y el archivo CSV resultante abierto.
