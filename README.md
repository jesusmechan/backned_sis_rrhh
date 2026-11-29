# Sistema de Gestión de RR. HH. — Consultora Contable Andina S.A.C.

## 1. Proyecto, problema e integrantes

**Nombre:** Sistema de Gestión de Recursos Humanos (RRHH Andina).

**Problema que resuelve:** la consultora (MYPE) gestiona personal, permisos, asistencia y planilla con Excel y WhatsApp, lo que genera errores de cálculo (AFP/ONP, horas extras, renta de 5.ª), falta de trazabilidad en aprobaciones y reportes tardíos. El sistema digitaliza personal, contratos, asistencia, permisos, horas extras, planillas, contabilidad de planilla, desempeño, reclutamiento, usuarios, reportes y auditoría, con un circuito de aprobación configurable por tipo de trámite.

| Integrante | Rol |
|------------|-----|
| Jesús Mechan Gonzales | Backend (API Spring Boot), base de datos, seguridad y despliegue |
| Jesús Pantoja Pantoja | Frontend web (React), app móvil (Flutter) y pruebas de UI |

> Completar fila(s) adicional(es) si el grupo tiene más integrantes según matrícula.

**Curso:** Integrador I — Sistemas Software (UTP).  
**Repositorio:** https://github.com/jesusmechan/backned_sis_rrhh  
**Tag de versión final:** `v1.0.0` (crear release al cerrar la entrega).

---

## 2. Tecnologías y versiones

| Componente | Tecnología | Versión |
|------------|------------|---------|
| Lenguaje | Java | 21 |
| Framework API | Spring Boot (+ Security, Data JPA, Validation, WebSocket) | 3.4.5 |
| Build | Apache Maven | 3.9+ |
| Base de datos | PostgreSQL | 16+ |
| Auth | JWT (access ~15 min + refresh 7 días) | jjwt 0.12.6 |
| Pruebas | JUnit 5 + Mockito + JaCoCo | (vía Spring Boot parent) |
| Frontend web | React + Vite | React 19 |
| App móvil | Flutter | (carpeta `mobile/`) |
| Exportes | Apache POI (Excel), OpenPDF (PDF) | — |
| Observabilidad | Actuator + Micrometer → Prometheus / Grafana | — |

---

## 3. Requisitos previos e instalación paso a paso

### Requisitos previos

- JDK **21**
- Apache **Maven** 3.9+
- **PostgreSQL** 16+ (local o Neon)
- (Opcional) Node.js 20+ para el frontend web
- (Opcional) Flutter SDK para la app móvil

### 3.1 Clonar el repositorio

```bash
git clone https://github.com/jesusmechan/backned_sis_rrhh.git
cd backned_sis_rrhh
```

Verifica en una ventana de **incógnito** que el repositorio sea **público** antes de entregar la URL.

### 3.2 Crear la base de datos

1. En pgAdmin, Query Tool sobre **`postgres`** (Auto commit activo) → ejecutar `database/00_create_database.sql`.
2. Query Tool sobre **`rrhh_andina`** → ejecutar en orden:
   - `database/schema.sql`
   - `database/data.sql`  
   Alternativa de un solo archivo: `database/01_install.sql` (equivale a schema + data).
3. Opcional para resetear demo: `database/02_reset.sql`.

Detalle: [`database/README.md`](database/README.md).

### 3.3 Configurar el backend (sin contraseñas reales en el repo)

```bash
cd backend
cp .env.example .env
# Windows: copy .env.example .env
```

Edita `backend/.env` (este archivo **no** se sube a Git):

```
DB_URL=jdbc:postgresql://127.0.0.1:5432/rrhh_andina
DB_USERNAME=postgres
DB_PASSWORD=tu_password_local
JWT_SECRET=genera_una_clave_propia_de_al_menos_32_caracteres
```

La configuración de Spring está en `backend/src/main/resources/application.yml` (equivalente a `application.properties`) y **no** incluye contraseñas reales: usa variables de entorno.

### 3.4 Ejecutar la API

```bash
cd backend
mvn spring-boot:run
```

O, tras empaquetar:

```bash
cd backend
mvn -DskipTests package
java -jar target/rrhh-api-1.0.0.jar
```

- API: http://localhost:8080  
- Swagger: http://localhost:8080/swagger-ui.html  
- Health: http://localhost:8080/actuator/health  

### 3.5 (Opcional) Frontend web

```bash
cd frontend
npm install
npm run dev
```

Abre http://localhost:5173 (Vite proxea `/api` al backend en `:8080`).

---

## 4. Usuarios y contraseñas de prueba por rol

Contraseña común de demo: **`Andina2026`**

| Usuario | Rol | Uso sugerido |
|---------|-----|--------------|
| `jesus.mechan` | ADMIN | Administración total, maestros, usuarios |
| `maria.vargas` | GERENCIA | Visión gerencial / aprobación |
| `carla.reyes` | RRHH | Planilla, personal, reportes |
| `jesus.pantoja` | JEFE | Bandeja de aprobación de área |
| `juan.espinoza` | EMPLEADO | Solicitudes, marcación, boletas |

Login API: `POST /api/auth/login`

```json
{ "nombreUsuario": "jesus.mechan", "password": "Andina2026" }
```

Rutas protegidas: header `Authorization: Bearer <accessToken>`.

---

## 5. Pruebas y cobertura

```bash
cd backend
mvn test
```

- Pruebas: **JUnit 5** + **Mockito** en `backend/src/test/java/…`
- Informe de cobertura **JaCoCo:** abre en el navegador  
  `backend/target/site/jacoco/index.html`  
  (se genera al terminar `mvn test`)

Integración (requiere PostgreSQL de IT):

```bash
cd backend
mvn verify
```

Colección Postman: carpeta [`postman/`](postman/).

---

## 6. Capturas, video y app desplegada

### Pantallas principales

Coloca capturas en `docs/capturas/` y enlázalas aquí (login, inicio, bandeja, planilla, reportes):

| Pantalla | Archivo |
|----------|---------|
| Login | `docs/capturas/01-login.png` |
| Inicio / dashboard | `docs/capturas/02-inicio.png` |
| Bandeja de aprobación | `docs/capturas/03-bandeja.png` |
| Planilla | `docs/capturas/04-planilla.png` |
| Reportes | `docs/capturas/05-reportes.png` |

<!-- Ejemplo al agregar archivos:
![Login](docs/capturas/01-login.png)
-->

### Video de exposición

**URL del video:** _[completar — YouTube No listado o Google Drive]_

### App desplegada

| Capa | URL |
|------|-----|
| Frontend | https://backned-sis-rrhh.pages.dev/ |
| API | https://backned-sis-rrhh-api.onrender.com |
| Health | https://backned-sis-rrhh-api.onrender.com/actuator/health |

APK / IPA: ver [`mobile/README.md`](mobile/README.md).

---

## Estructura del repositorio (rúbrica 4.1)

El módulo Maven de la API está en `backend/` (monorepo con frontend y móvil). Mapeo a la estructura mínima pedida:

```
backned_sis_rrhh/
├── backend/
│   ├── src/main/java/pe/andina/rrhh/
│   │   ├── adapter/…          # controllers (entrada web) y persistencia
│   │   ├── application/…      # services, DTO, puertos
│   │   ├── domain/model/…     # model
│   │   ├── config/            # Security, OpenAPI, CORS
│   │   ├── controller/        # controladores adicionales
│   │   ├── dao/ · service/ · model/
│   │   └── RrhhApplication.java
│   ├── src/main/resources/
│   │   ├── application.yml    # sin contraseñas reales (usa .env)
│   │   └── db/
│   ├── src/test/java/…        # JUnit 5 / Mockito
│   ├── pom.xml
│   ├── Dockerfile
│   └── .env.example
├── database/
│   ├── 00_create_database.sql
│   ├── schema.sql
│   ├── data.sql
│   ├── 01_install.sql         # atajo = schema + data
│   └── 02_reset.sql
├── docs/                      # informe, diagramas, seguridad, planes
├── frontend/                  # React + Vite (opcional para demo web)
├── mobile/                    # Flutter (opcional)
├── postman/                   # colección de pruebas API
├── .gitignore                 # excluye target/, .idea/, .env, credenciales
└── README.md                  # este archivo
```

### Buenas prácticas Git (rúbrica 4.3)

- Cada integrante aporta commits propios con mensajes descriptivos (`feat:`, `fix:`, `docs:`).
- Trabajo en ramas (`dev-jmechan`, `dev-jpantoja`) e integración vía **Pull Requests** hacia `main`.
- Versión final: tag / release **`v1.0.0`**.
- No versionar contraseñas reales, `target/`, `.idea/` ni `.env` (ver `.gitignore`).

---

## Documentación adicional

| Documento | Contenido |
|-----------|-----------|
| [`docs/informe-final/`](docs/informe-final/) | Informe final (colocar aquí el PDF/Word oficial del grupo) |
| [`docs/seguridad/HALLAZGOS_OWASP_ZAP.md`](docs/seguridad/HALLAZGOS_OWASP_ZAP.md) | Reporte de hallazgos OWASP ZAP |
| [`docs/diagrams/`](docs/diagrams/) | Diagramas de arquitectura y flujos |
| [`docs/laboratorio-ux/`](docs/laboratorio-ux/) | UX: empatía, sketches, wireframes, mockups |
| [`docs/ARQUITECTURA_DE_PROYECTO.md`](docs/ARQUITECTURA_DE_PROYECTO.md) | Arquitectura hexagonal |
| [`docs/API.md`](docs/API.md) | Endpoints |
| [`docs/BASE_DE_DATOS.md`](docs/BASE_DE_DATOS.md) / [`docs/MER.md`](docs/MER.md) | Modelo de datos |
| [`docs/PRUEBAS.md`](docs/PRUEBAS.md) | Flujos de prueba |
| [`docs/DEPLOY.md`](docs/DEPLOY.md) | Neon + Render + Cloudflare Pages |
| [`docs/OBSERVABILIDAD.md`](docs/OBSERVABILIDAD.md) | Prometheus + Grafana |
