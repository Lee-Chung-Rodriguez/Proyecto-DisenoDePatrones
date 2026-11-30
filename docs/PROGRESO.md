# Progreso de la actualización a MySQL

Fuente de continuidad: si la sesión se interrumpe, continuar desde este archivo y desde los archivos del proyecto.
Base de trabajo: `Proyecto-DisenoDePatrones_InterfazGrafica.zip` (única versión usada).

## Etapas
1. Inspección y plan — **hecha**.
2. Base de datos MySQL y conexión JDBC — **hecha** (SQL sin ejecutar contra MySQL real).
3. Inicio de sesión, roles y permisos — **hecha** (ver detalle).
4. Integración de los 7 módulos — **hecha** (compila; sin probar contra MySQL real).
5. Correcciones, pruebas y documentación — **hecha** salvo las pruebas con MySQL real (docs/PRUEBAS_MYSQL.md).

## Hallazgos de la inspección (resumen)
- Compila con JDK 21. Persistencia real solo en reservas; el resto (habitaciones, paquetes, servicios, pagos, facturas, check-in, configuración) vive en memoria o fijo en el código.
- `VentanaLogin` cae a `UsuarioRepositoryMemoria`; `ReservaRepositoryMongo` es en realidad un mapa en memoria; `ContextoHotel.crear(usuario, mysql)` admite modo memoria.
- `AccesoDB` tenía usuario/clave escritos en el código.
- El SQL anterior no coincidía con Java (`HabitacionSimple` cap. 1 vs `Simple` cap. 2) y solo tenía 2 roles.
- Los archivos fuente usan fin de línea CRLF.

## Etapa 2 — hecha
- `sql/hotel_hospedaje.sql` (15 tablas, FKs, CHECK, índices, seeds, `fn_tiene_permiso`, 9 procedimientos, cuenta `hotel_app`, consultas de verificación). **No ejecutado contra MySQL.**
- `hotel.seguridad.ClaveHash` (PBKDF2-HMAC-SHA256 con sal).
- `hotel.database`: `ConfigBD` (propiedad de sistema > variable de entorno > `config/hotel.properties`), `AccesoDB`, `ErrorPersistencia`, `PruebaConexion`. `config/hotel.properties.example`; `config/hotel.properties` en `.gitignore`.

## Etapa 3 — hecha
- Nuevos: `Permiso` (enum = `permisos.codigo`), `PermisoDenegadoException`, `vista/ArranqueBD` (Reintentar / Cerrar el sistema).
- Reescritos: `Usuario` (id + permisos, `tiene/exigir`), `UsuarioRepositorySQL` (sp_Usuario_Autenticar + verificación PBKDF2 + sp_Usuario_Permisos), `VentanaLogin` (campo de contraseña ahora `JPasswordField`, sin fallback; `.form` actualizado), `VentanaPrincipal` (solo crea las pestañas permitidas).
- Eliminado: `UsuarioRepositoryMemoria`. `ContextoHotel.crear(Usuario)` ya no tiene modo memoria; `paraDisenador()` solo para la vista previa de NetBeans.
- Pruebas ejecutadas sin MySQL: hash/verificación, hashes del seed, permisos, error claro sin configuración y con MySQL caído (12/12).

## Etapa 4 — hecha (compila, JDK 21; NO probada contra MySQL)
- `hotel.repositorio`: `ClienteRepositorio`, `HabitacionRepositorio`, `ServicioRepositorio`, `PagoRepositorio`, `ConfiguracionRepositorio`, `CategoriaRepositorio`, `PaqueteRepositorio`; `seguridad.UsuarioAdminRepository`. Todos usan PreparedStatement/CallableStatement, validan el permiso (`usuario.exigir`) y usan transacciones donde hay varias escrituras.
- Reservas: `ReservaRepository`/`ReservaRepositorySQL`/`GestorReservas`, `Recepcion`, `Caja`, `HotelFacade` reescritos (crear, modificar, cancelar, check-in, check-out con pago+factura atómicos). `ReservaRepositoryMongo` eliminado.
- Patrones: Decorator (precios desde MySQL + `ServicioExtraDecorator`), Prototype (`CatalogoPaquetes` sobre `PaqueteRepositorio`), Abstract Factory (`CategoriaConfig`, `FabricaCategorias`, `CategoriaPersonalizadaFactory`), Singleton (`ConfiguracionHotel` lee/guarda en MySQL), Factory Method (`reconstruirHabitacion`), Builder (id provisional), Adapter (`getMedio`).
- Paneles: Reservas (+ botón Modificar, estado real, errores visibles), Habitaciones (tipos y tarifas desde MySQL; registrar o actualizar), Categorías, Paquetes, Servicios (contratar a una reserva), Pagos (cada intento se registra; historial y factura), Configuración (editar hotel + administrar usuarios). Cada acción se deshabilita si el perfil no tiene el permiso. Sin SQL escondido ni excepciones tragadas.
- Prueba de humo ejecutada: los 7 paneles se crean y refrescan en modo diseñador sin base de datos (9/9).
- Pendiente de verificar con MySQL real: todo el flujo de reservas/check-in/check-out, SQL completo, permisos reales por rol.
- Limitaciones conocidas: Habitaciones muestra solo 9 tarjetas (diseño original); si la pasarela simulada aprueba y la BD falla al registrar la salida, el cobro simulado queda sin registro (se informa el error); el subtotal del check-out ahora incluye servicios contratados.

## Decisiones de diseño
- Roles: `ADMIN`, `RECEPCION`, `CONSULTA`; permisos en tablas `permisos`/`rol_permiso`. Los procedimientos que escriben verifican el permiso en la BD con `fn_tiene_permiso`; la app además oculta/bloquea según los mismos permisos.
- IDs de reserva `R000001…` y facturas `F001-0001…` salen de `sp_GenerarCorrelativo` (atómico).
- Check-out: reserva `FINALIZADA` + habitación `LIBRE` + factura (igual que la interfaz original); check-in: reserva `EN_CURSO` + habitación `OCUPADA`.
- Cancelar = estado `CANCELADA` (se conserva el historial).
- Contraseñas de ejemplo: `admin/Admin2026!`, `recepcion/Recepcion2026!`, `consulta/Consulta2026!` (cambiar antes de uso real).
- Decorator y Prototype pasarán a leer precios/servicios desde MySQL (etapa 4); el Builder dejará de inventar ids con el reloj.

## Etapa 5 — hecha (excepto pruebas con MySQL)
- `test/hotel/pruebas/PruebasSinBD.java`: 49 pruebas ejecutadas y correctas (seguridad, SQL vs Java, patrones, SOLID).
- `LEEME.txt` reescrito (puesta en marcha, usuarios y permisos, tablas, pestañas, paquetes, pruebas, limitaciones).
- `docs/uml/uml_hotel_v3.puml` (solo código PlantUML; no se pudo renderizar aquí, revisar al abrirlo). v2 se conserva.
- `docs/PRUEBAS_MYSQL.md`: 20 pruebas manuales PENDIENTES.
- `nbproject/project.properties`: javac.source/target 24 -> 21 (compila con --release 21).

## Pendiente
Ejecutar el SQL y `docs/PRUEBAS_MYSQL.md` en una máquina con MySQL y corregir lo que aparezca.
