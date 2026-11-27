\# PickUtez



Aplicación móvil para Android desarrollada en \*\*Kotlin y Jetpack Compose\*\* bajo la arquitectura \*\*MVVM\*\* con enfoque \*\*offline-first\*\* (Room + Jetpack DataStore) e integración REST con \*\*Oracle ORDS\*\* (`pick\_api`).



\---



\## Integrantes del Equipo y Matrículas



\* \*\*Carlos\*\* — Matrícula: `20253ds043`

\* \*\*Galilea\*\* — Matrícula: `20253ds050`

\* \*\*Marco\*\* — Matrícula: `20253rd035`

\* \*\*Fernanda\*\* — Matrícula: `20253ds039`

\* \*\*Emir\*\* — Matrícula: `20243ds073`



\---



\## Descripción de la Solución



\*\*PickUtez\*\* permite gestionar pedidos y catálogo para la cafetería universitaria con soporte para dos roles (`CLIENTE` y `PERSONAL`):



\* \*\*Arquitectura MVVM y Estado Reactivo:\*\* Uso de `StateFlow` para mantener el estado de la interfaz y `SharedFlow` para eventos únicos (mensajes y navegación), aplicando \*State Hoisting\* en componentes reutilizables.

\* \*\*Persistencia Local y Sincronización:\*\*

&#x20; \* \*\*Jetpack DataStore:\*\* Persistencia de la sesión activa (`UserSession`).

&#x20; \* \*\*Room:\*\* Almacenamiento local de productos (`ProductEntity`) y artículos del carrito (`CartItemEntity`) con flujos reactivos (`Flow`) y banderas de sincronización (`isSynced`, `isDeleted`) para operar sin conexión y sincronizar cambios pendientes.

\* \*\*Flujos por Rol:\*\*

&#x20; \* \*\*Cliente (`CLIENTE`):\*\* Consulta el menú disponible, arma su carrito y envía pedidos (`PENDIENTE`) seleccionando método de pago (`EFECTIVO` o `TARJETA`).

&#x20; \* \*\*Personal (`PERSONAL`):\*\* Administra el catálogo (crear, editar, eliminar y capturar fotografía con `Camera` + `FileProvider`) y gestiona órdenes (marcar como `LISTO` o eliminar).

\* \*\*Integración con Oracle ORDS (`pick\_api`):\*\* Endpoints REST respaldados por bloques PL/SQL con lectura de cuerpos JSON (`JSON\_OBJECT\_T`), normalización de datos y transmisión fragmentada de `CLOB` (`DBMS\_LOB.substr` + `HTP.prn`).



\---



\## Instrucciones Básicas de Ejecución



\### 1. Backend / Base de Datos (Oracle ORDS)

1\. Abre \*\*Oracle Database Actions\*\* → \*\*Desarrollo\*\* → \*\*SQL\*\*.

2\. Ejecuta los scripts de definición de tablas (`productos`, `pedidos`, usuarios) y del módulo ORDS `pick\_api`.

3\. Verifica en `user\_ords\_templates` y `user\_ords\_handlers` que las plantillas y métodos estén registrados y permite unos segundos para la actualización de caché de enrutamiento.



\### 2. Aplicación Android (Android Studio)

1\. Clona el repositorio y abre el proyecto en \*\*Android Studio\*\*.

2\. Revisa la URL base de Oracle ORDS en la configuración de red (`Retrofit` / `ApiService`) y asegúrate de que el dispositivo o emulador tenga acceso a internet (`INTERNET` en `AndroidManifest.xml`).

3\. Sincroniza Gradle, selecciona un emulador o dispositivo físico Android y ejecuta la aplicación (`Shift + F10`).



\---



\## Endpoints Principales (`pick\_api`)



| Método | Ruta | Descripción |

| :--- | :--- | :--- |

| `POST` | `api/auth/login` | Inicio de sesión de usuario |

| `POST` | `api/auth/register` | Registro de nuevo usuario |

| `POST` | `api/users/{matricula}` | Actualización de datos de perfil por matrícula |

| `GET` | `api/products` | Consulta del catálogo de productos |

| `POST` | `api/products` | Alta de nuevo producto |

| `POST` | `api/products/update` | Actualización de producto (enviando `id` en el cuerpo JSON) |

| `POST` | `api/products/delete` | Eliminación de producto (enviando `id` en el cuerpo JSON) |

| `GET` | `api/orders` | Consulta de pedidos |

| `POST` | `api/orders` | Registro de un nuevo pedido |

| `POST` | `api/orders/status` | Cambio de estado de un pedido (enviando `id` y `estado` en el cuerpo JSON) |

| `POST` | `api/orders/delete` | Eliminación de un pedido (enviando `id` en el cuerpo JSON) |

