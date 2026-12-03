# Tercer parcial: PrestaLibro

**Asignatura:** Pruebas de Software, Ingeniería de Software, V semestre
**Fecha:** 3 de diciembre de 2026
**Duración:** 2 horas
**Nota:** de 0,0 a 5,0

Usted recibe un sistema que ya funciona: una API en Spring Boot y una pantalla en React para los préstamos de una biblioteca universitaria. Su trabajo es **escribir las pruebas**: de integración entre clases, de API con MockMvc y de extremo a extremo (E2E) con Playwright.

## Reglas

> **Parcial individual: el uso de IA está prohibido por las reglas del curso.**

- El trabajo es **individual**. No se permite compartir código ni recibir ayuda de otras personas.
- **Está prohibido usar herramientas de IA**: ChatGPT, Copilot, Claude, Gemini, Cursor, Codeium, extensiones del editor que completen código con IA, etc. Desactívelas antes de empezar.
- Puede consultar la documentación oficial (Spring, JUnit, AssertJ, Mockito, Playwright) y el material del curso.
- **No modifique el código del sistema** (`backend/src/main/` ni `frontend/src/`). Si cree que encontró un defecto, descríbalo en la sección "Mi entrega".
- No borre las pruebas guía que trae el proyecto.
- No borre ni modifique AGENTS.md, CLAUDE.md, GEMINI.md, .github/ ni .cursor/. Hacerlo anula el parcial.
- El docente revisa el **historial de commits** y **habrá sustentación**. Si no sustenta un punto, ese punto vale 0.

## Requisitos

| Herramienta | Versión | Cómo verificarla |
|---|---|---|
| JDK | 21 | `java -version` debe mostrar `21` |
| Node.js | 24 | `node -v` debe mostrar `v24.x` |
| Git | cualquiera reciente | `git --version` |

No necesita instalar Maven: el backend trae el Maven Wrapper (`mvnw` y `mvnw.cmd`).

## Cómo empezar

1. Abra el repositorio del parcial: <https://github.com/josealfredore2604/parcial3-pruebas-prestalibro>
2. Haga clic en **"Use this template"** → **"Create a new repository"**.
3. Póngale de nombre `parcial3-pruebas-<apellido>-<nombre>`, por ejemplo `parcial3-pruebas-gomez-ana`, y márquelo como **público**.
4. Clone **su repositorio nuevo**, no el del docente:

   ```bash
   git clone https://github.com/<su-usuario>/parcial3-pruebas-<apellido>-<nombre>.git
   cd parcial3-pruebas-<apellido>-<nombre>
   ```

5. Haga commits a medida que avanza y súbalos con `git push`.

## Cómo ejecutar

### Backend

Mac / Linux:

```bash
cd backend
./mvnw spring-boot:run
```

Windows (PowerShell):

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`. Pruébela con:

```bash
curl http://localhost:8080/api/libros
```

La primera vez Maven descarga las dependencias y puede tardar unos minutos.

### Frontend

En otra terminal (igual en Mac, Linux y Windows):

```bash
cd frontend
npm install
npm run dev
```

La pantalla queda en `http://localhost:5180`. Las peticiones a `/api` se envían al backend en el puerto 8080, así que el backend debe estar corriendo.

### Pruebas del backend (puntos 1 y 2)

Mac / Linux:

```bash
cd backend
./mvnw test
./mvnw test -Dtest=PrestamoIntegracionTest
./mvnw test -Dtest=PrestamoControllerTest
```

Windows (PowerShell):

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd test "-Dtest=PrestamoIntegracionTest"
.\mvnw.cmd test "-Dtest=PrestamoControllerTest"
```

### Pruebas E2E (punto 3)

```bash
cd frontend
npm install
npx playwright install chromium
npx playwright test
npx playwright test --ui
npx playwright show-report
```

`npx playwright test` levanta solo el backend y el frontend si no están corriendo. Si ya los tiene abiertos, los reutiliza; en ese caso reinicie el backend antes de correr las pruebas para empezar con los datos iniciales.

## El sistema

### Reglas de negocio

| Regla | Valor |
|---|---|
| Préstamos activos por estudiante | Máximo **3**. El cuarto se rechaza con **409** |
| Duración del préstamo | **7 días**. Fecha límite = fecha del préstamo + 7 |
| Multa por retraso | **1.000** por cada día después de la fecha límite |
| Tope de la multa | **20.000** (se alcanza con 20 días de retraso) |
| Devolver el mismo día de la fecha límite o antes | Multa 0 |
| Libro sin ejemplares disponibles | No se presta: **409** |
| Devolver un préstamo ya devuelto | **409** |
| Préstamo, estudiante o libro inexistente | **404** |
| Datos faltantes o con formato inválido | **400** con un mensaje |
| Fecha de devolución anterior a la del préstamo | **400** |

Al prestar, el sistema revisa en este orden: que exista el estudiante, que exista el libro, el límite de 3 préstamos y, por último, los ejemplares disponibles. Prestar descuenta un ejemplar del libro y devolver lo repone.

Las fechas siempre llegan en la petición, en formato `AAAA-MM-DD`. El sistema no usa la fecha del día, así que todo se puede probar con fechas fijas.

**Ejemplo:** un préstamo del `2026-12-01` vence el `2026-12-08`. Si se devuelve el `2026-12-11` tiene 3 días de retraso y la multa es 3.000. Si se devuelve el `2027-01-15` tiene 38 días de retraso, pero la multa es 20.000.

### Datos iniciales

Cada vez que arranca, el backend crea estos datos en una base H2 en memoria:

| id | Estudiante |
|---|---|
| 1 | Ana María Gómez |
| 2 | Carlos Andrés Pérez |
| 3 | Laura Valentina Ríos |
| 4 | Santiago Morales |
| 5 | Daniela Ospina |
| 6 | Juan Felipe Cárdenas |

| id | Libro | Autor | Ejemplares |
|---|---|---|---|
| 1 | Cien años de soledad | Gabriel García Márquez | 5 |
| 2 | Clean Code | Robert C. Martin | 4 |
| 3 | Ingeniería de software | Ian Sommerville | 3 |
| 4 | El túnel | Ernesto Sabato | 3 |
| 5 | Cálculo de una variable | James Stewart | 2 |
| 6 | La vorágine | José Eustasio Rivera | 1 |
| 7 | Estructuras de datos en Java | Mark Allen Weiss | 0 |

### Contrato de la API

Todas las respuestas son JSON. Los errores tienen siempre la forma `{"mensaje": "..."}`.

| Método | Ruta | Cuerpo | Respuestas |
|---|---|---|---|
| `GET` | `/api/libros` | | **200** con la lista de libros |
| `GET` | `/api/estudiantes` | | **200** con la lista de estudiantes, ordenada por nombre |
| `GET` | `/api/prestamos` | | **200** con los préstamos **activos** |
| `GET` | `/api/prestamos/{id}` | | **200** con el préstamo · **404** |
| `POST` | `/api/prestamos` | `{"estudianteId": 1, "libroId": 4, "fechaPrestamo": "2026-12-01"}` | **201** con el préstamo y el encabezado `Location: /api/prestamos/{id}` · **400** · **404** · **409** |
| `POST` | `/api/prestamos/{id}/devolucion` | `{"fechaDevolucion": "2026-12-11"}` | **200** con el préstamo devuelto y su multa · **400** · **404** · **409** |

Respuesta de un préstamo:

```json
{
  "id": 1,
  "estudianteId": 1,
  "nombreEstudiante": "Ana María Gómez",
  "libroId": 4,
  "tituloLibro": "El túnel",
  "fechaPrestamo": "2026-12-01",
  "fechaLimite": "2026-12-08",
  "fechaDevolucion": null,
  "multa": 0,
  "estado": "ACTIVO"
}
```

Después de devolverlo, `fechaDevolucion` tiene la fecha, `multa` el valor calculado y `estado` es `"DEVUELTO"`.

Mensajes de error exactos:

| Situación | Código | `mensaje` |
|---|---|---|
| Falta `estudianteId` | 400 | `El estudiante es obligatorio` |
| Falta `libroId` | 400 | `El libro es obligatorio` |
| Falta `fechaPrestamo` | 400 | `La fecha del préstamo es obligatoria` |
| Falta `fechaDevolucion` | 400 | `La fecha de devolución es obligatoria` |
| Faltan varios campos | 400 | Los mensajes anteriores unidos con `; `, en orden alfabético del nombre del campo |
| JSON mal formado o fecha con formato inválido | 400 | `El cuerpo de la petición no es válido` |
| `id` que no es un número | 400 | `El valor de id no es válido` |
| Devolución antes de la fecha del préstamo | 400 | `La fecha de devolución no puede ser anterior a la fecha del préstamo` |
| Estudiante inexistente | 404 | `No existe el estudiante {id}` |
| Libro inexistente | 404 | `No existe el libro {id}` |
| Préstamo inexistente | 404 | `No existe el préstamo {id}` |
| Cuarto préstamo activo | 409 | `El estudiante ya tiene 3 préstamos activos` |
| Libro sin ejemplares | 409 | `El libro no tiene ejemplares disponibles` |
| Préstamo ya devuelto | 409 | `El préstamo ya fue devuelto` |

### Capas del backend

```text
backend/src/main/java/co/edu/cue/prestalibro/
├── PrestaLibroApplication.java
├── DatosIniciales.java              Carga los estudiantes y libros al arrancar
├── modelo/                          Entidades JPA: Estudiante, Libro, Prestamo
├── repositorio/                     Repositorios Spring Data JPA
├── servicio/
│   ├── CalculadoraMulta.java        Cálculo puro de días de retraso y multa
│   ├── PrestamoServicio.java        Reglas de préstamo y devolución
│   ├── CatalogoServicio.java        Consulta de libros y estudiantes
│   ├── DetallePrestamo.java         Lo que devuelve el servicio
│   └── *Exception.java              RecursoNoEncontrado (404), OperacionNoPermitida (409), DatoInvalido (400)
└── web/
    ├── PrestamoController.java      /api/prestamos
    ├── CatalogoController.java      /api/libros y /api/estudiantes
    ├── SolicitudPrestamo.java       Cuerpo del POST, con validaciones
    ├── SolicitudDevolucion.java
    └── ManejadorErrores.java        @RestControllerAdvice: convierte excepciones en {"mensaje": "..."}
```

```text
Navegador ──▶ frontend (Vite :5180) ──/api──▶ PrestamoController ──▶ PrestamoServicio ──▶ CalculadoraMulta
   ▲                                              ▲                        │
 Playwright (punto 3)                     MockMvc (punto 2)                └──▶ Repositorios ──▶ H2
                                                                          Integración (punto 1)
```

### La pantalla

Una sola página con:

- la tabla **Catálogo** (`data-testid="catalogo"`); la celda de disponibles de cada libro tiene `data-testid="disponibles-{id}"`;
- el formulario **Nuevo préstamo**, con los campos `Estudiante`, `Libro` y `Fecha del préstamo` y el botón **Prestar**;
- la tabla **Préstamos activos** (`data-testid="prestamos-activos"`), con el campo `Fecha de devolución` y un botón **Devolver** por fila, cuyo nombre accesible es `Devolver {título} de {estudiante}`, por ejemplo `Devolver El túnel de Daniela Ospina`;
- un aviso de éxito con `role="status"` y un área de error con `role="alert"`, que muestra el `mensaje` que devuelve la API.

Textos del aviso:

- al prestar: `Préstamo registrado: {título} para {estudiante}. Fecha límite: {AAAA-MM-DD}`;
- al devolver: `Devolución registrada: {título}. Multa: ${valor}`, por ejemplo `Multa: $3.000`.

## Pruebas guía y funciones de apoyo

El proyecto trae **una prueba de cada tipo** que funciona. Úsela como modelo y escriba sus pruebas en el mismo archivo:

| Tipo | Archivo | Qué trae para ayudarle |
|---|---|---|
| Integración | `backend/src/test/java/co/edu/cue/prestalibro/servicio/PrestamoIntegracionTest.java` | `crearEstudiante(nombre)` y `crearLibro(titulo, ejemplares)` guardan datos en H2 |
| API con MockMvc | `backend/src/test/java/co/edu/cue/prestalibro/web/PrestamoControllerTest.java` | `prestamoActivo(id)` arma un `DetallePrestamo` del `2026-12-01` con fecha límite `2026-12-08` |
| E2E | `frontend/e2e/catalogo.spec.js` (escriba las suyas en `frontend/e2e/prestamos.spec.js`) | `frontend/e2e/apoyo.js`, ver abajo |

Funciones de `frontend/e2e/apoyo.js`, que llaman a la API directamente:

| Función | Qué hace |
|---|---|
| `buscarEstudiante(request, nombre)` | Devuelve el estudiante con ese nombre, con su `id` |
| `buscarLibro(request, titulo)` | Devuelve el libro con ese título, con su `id` y sus `ejemplaresDisponibles` actuales |
| `prestarPorApi(request, nombre, titulo, fecha)` | Crea un préstamo sin usar la pantalla. Sirve para preparar datos |
| `devolverPrestamosDe(request, nombre)` | Devuelve todos los préstamos activos de ese estudiante. Sirve para limpiar |

Ejemplo de limpieza al final de cada prueba:

```js
import { devolverPrestamosDe, prestarPorApi } from './apoyo.js'

test.afterEach(async ({ request }) => {
  await devolverPrestamosDe(request, 'Daniela Ospina')
})
```

## Puntos del parcial

Una prueba vale solo si **fallaría cuando la regla se rompe**. Una prueba que no verifica nada, que solo comprueba que algo "no es nulo" o que no pasa, vale 0. En cada caso verifique lo que pide la columna "Resultado esperado".

**Orden sugerido para las 2 horas:** preparar el proyecto y correr las pruebas guía (10 min), punto 2 (30 min), punto 1 (35 min), punto 3 (35 min) y punto 4 (10 min). Haga un commit y un `git push` cada vez que termine un caso: así el punto 4 se va cumpliendo solo.

### Punto 1. Pruebas de integración entre clases (1,5)

Pruebe `PrestamoServicio` junto con `CalculadoraMulta`, los repositorios y la base H2, **sin simulados** (sin Mockito). Use `@DataJpaTest` con `@Import`, como en la prueba guía. Cree los datos de cada prueba con `crearEstudiante` y `crearLibro`, y los préstamos con `servicio.prestar(...)`.

| Caso | Entrada | Resultado esperado |
|---|---|---|
| 1.1 Límite de préstamos (0,4) | Un estudiante con 3 préstamos activos pide un cuarto libro | Se lanza `OperacionNoPermitidaException` con el mensaje `El estudiante ya tiene 3 préstamos activos`, y en la base el estudiante sigue con 3 préstamos activos (`prestamos.countByEstudianteIdAndFechaDevolucionIsNull(id)`) |
| 1.2 Multa y tope (0,4) | Dos préstamos del `2026-12-01`: uno devuelto el `2026-12-11` y otro el `2027-01-15` | El primero tiene multa 3.000 y estado `DEVUELTO`; el segundo, multa 20.000 (no 38.000) |
| 1.3 Devolver dos veces (0,4) | Se devuelve un préstamo el `2026-12-05` y luego se intenta devolver otra vez el `2026-12-20` | La segunda vez se lanza `OperacionNoPermitidaException` con `El préstamo ya fue devuelto`, y en la base (`prestamos.findById(id)`) la fecha de devolución sigue siendo `2026-12-05` |
| 1.4 Caso libre (0,3) | Diseñe usted el caso | Una regla distinta de las anteriores, por ejemplo devolver el mismo día de la fecha límite, un libro sin ejemplares o una fecha de devolución anterior al préstamo. Explique en un comentario de una línea qué regla prueba |

### Punto 2. Pruebas de API con MockMvc (1,5)

Pruebe `PrestamoController` con `@WebMvcTest` y el servicio simulado con `@MockitoBean`, como en la prueba guía. Aquí no hay base de datos: usted decide qué devuelve o qué lanza el servicio con `when(...).thenReturn(...)` o `when(...).thenThrow(...)`. Envíe el cuerpo con `.contentType(MediaType.APPLICATION_JSON).content("...")`.

| Caso | Entrada | Resultado esperado |
|---|---|---|
| 2.1 Préstamo creado (0,4) | `POST /api/prestamos` con `{"estudianteId": 1, "libroId": 4, "fechaPrestamo": "2026-12-01"}`. El servicio simulado devuelve `prestamoActivo(7L)` | **201**, encabezado `Location: /api/prestamos/7` y JSON con `id` 7 y `estado` `ACTIVO`. Con `verify`, el servicio se llamó con `1L`, `4L` y `LocalDate.of(2026, 12, 1)` |
| 2.2 Validación (0,4) | `POST /api/prestamos` con `{"estudianteId": 1, "libroId": 4}` | **400** con `{"mensaje": "La fecha del préstamo es obligatoria"}`, y el servicio **no** se llamó (`verifyNoInteractions(servicio)`) |
| 2.3 Errores del servicio (0,4) | a) `POST /api/prestamos/99/devolucion` con `{"fechaDevolucion": "2026-12-10"}` y el servicio lanza `new RecursoNoEncontradoException("No existe el préstamo 99")`. b) `POST /api/prestamos` con un cuerpo válido y el servicio lanza `new OperacionNoPermitidaException("El estudiante ya tiene 3 préstamos activos")` | a) **404** con `{"mensaje": "No existe el préstamo 99"}`. b) **409** con `{"mensaje": "El estudiante ya tiene 3 préstamos activos"}`. Pueden ser dos pruebas |
| 2.4 Caso libre (0,3) | Diseñe usted el caso | Otro código o ruta del contrato, por ejemplo una fecha con formato inválido o la devolución exitosa con su multa. Explique en un comentario de una línea qué verifica |

### Punto 3. Pruebas E2E con Playwright (1,5)

Escriba las pruebas en `frontend/e2e/prestamos.spec.js`. Use selectores por rol o etiqueta: `page.getByLabel('Estudiante', { exact: true }).selectOption({ label: '...' })`, `page.getByLabel('Fecha del préstamo').fill('2026-12-01')`, `page.getByRole('button', { name: 'Prestar' })`, `page.getByRole('alert')`, `page.getByRole('status')`.

**Cada prueba debe dejar los datos como los encontró**: devuelva al final los préstamos que creó, con `devolverPrestamosDe`. Las pruebas deben pasar también si se ejecutan dos veces seguidas sin reiniciar el backend.

| Caso | Pasos | Resultado esperado |
|---|---|---|
| 3.1 Prestar (0,4) | Elegir `Daniela Ospina`, el libro `El túnel` y la fecha `2026-12-01`, y hacer clic en **Prestar** | El aviso (`role="status"`) dice `Préstamo registrado: El túnel para Daniela Ospina. Fecha límite: 2026-12-08` y la tabla de préstamos activos (`getByTestId('prestamos-activos')`) contiene `Daniela Ospina` |
| 3.2 Límite visible (0,4) | Crear 3 préstamos para `Juan Felipe Cárdenas` con `prestarPorApi` y luego intentar un cuarto desde la pantalla | El área de error (`role="alert"`) muestra `El estudiante ya tiene 3 préstamos activos` |
| 3.3 Devolver (0,4) | Crear con `prestarPorApi` un préstamo de `Clean Code` para `Santiago Morales` del `2026-12-01`. Poner `2026-12-11` en **Fecha de devolución** y hacer clic en el botón **Devolver Clean Code de Santiago Morales** | El aviso dice `Devolución registrada: Clean Code. Multa: $3.000` y ese botón ya no está en la pantalla |
| 3.4 Caso libre (0,3) | Diseñe usted el caso | Otro flujo o error visible, por ejemplo un libro sin ejemplares o prestar sin elegir estudiante |

### Punto 4. Entrega (0,5)

| Criterio | Valor |
|---|---|
| El pipeline de GitHub Actions (`Pruebas`) está **en verde** en su repositorio con todas sus pruebas | 0,2 |
| **Mínimo 6 commits** con mensajes que describan el avance, por ejemplo `Prueba de integración del límite de préstamos`. Un solo commit al final no cuenta | 0,2 |
| Sección **"Mi entrega"** al final de este README, completa | 0,1 |

El pipeline está en `.github/workflows/pruebas.yml` y corre solo con cada `git push`. Primero corre el job **Integridad del parcial**, que revisa que no se hayan borrado ni modificado los archivos protegidos ni el código del sistema; si falla, el pipeline no queda en verde. Véalo en la pestaña **Actions** de su repositorio. Tarda unos 3 minutos.

## Qué se entrega

En Moodle, **el link de su repositorio** (`https://github.com/<su-usuario>/parcial3-pruebas-<apellido>-<nombre>`), antes de la hora de cierre. Los commits posteriores al cierre no se tienen en cuenta.

## Problemas comunes

| Problema | Solución |
|---|---|
| `./mvnw: Permission denied` (Mac / Linux) | `chmod +x backend/mvnw` |
| `JAVA_HOME is not defined correctly` o se usa otra versión de Java | Mac / Linux: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` en Mac, o la ruta de su JDK 21 en Linux. Windows: en *Variables de entorno*, `JAVA_HOME` = carpeta del JDK 21 (sin `\bin`), y `%JAVA_HOME%\bin` en el `Path`. Abra una terminal nueva y verifique con `java -version` |
| `Port 8080 was already in use` | Cierre el otro backend. Mac / Linux: `lsof -i :8080` y `kill <PID>`. Windows: `netstat -ano \| findstr :8080` y `taskkill /PID <PID> /F` |
| `Port 5180 is already in use` | Igual que el anterior, con el puerto 5180 |
| `Executable doesn't exist` o `browserType.launch` al correr Playwright | Falta Chromium: `npx playwright install chromium` |
| Errores de sintaxis o `Unsupported engine` en `npm install` | Node es viejo. Instale Node 24 y verifique con `node -v` |
| Las pruebas E2E fallan la segunda vez | Una prueba dejó préstamos activos. Reinicie el backend y corrija la limpieza de la prueba |
| El job `Integridad del parcial` falla en GitHub Actions | Borró, cambió o agregó un archivo protegido. El log dice cuál. Borre los archivos agregados y restaure los demás con `git checkout $(git rev-list --max-parents=0 HEAD) -- <archivo>`, haga commit y push. Mientras ese job falle, los de backend y E2E no corren |
| `Timed out waiting ... from config.webServer` | La primera vez Maven descarga dependencias. Ejecute antes `./mvnw spring-boot:run` una vez en `backend/` |

## Mi entrega

**Nombre:**

**Cómo ejecuté las pruebas** (sistema operativo y comandos):

**Casos libres** (qué prueba cada uno):

- Punto 1 (caso 1.4):
- Punto 2 (caso 2.4):
- Punto 3 (caso 3.4):

**Observaciones** (defectos encontrados, dificultades):
