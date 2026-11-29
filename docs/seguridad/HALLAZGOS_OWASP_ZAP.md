# Hallazgos OWASP ZAP — Sistema RRHH Andina

**Fecha escaneo inicial (antes):** 29 / 11 / 2026  
**Fecha re-escaneo (después):** 29 / 11 / 2026  
**Objetivo:** `http://localhost:8080` (vía `host.docker.internal` desde Docker)  
**Herramienta:** OWASP ZAP (`ghcr.io/zaproxy/zaproxy:stable`)  
**Modo:** Baseline (Swagger UI) + API Scan (OpenAPI `/v3/api-docs` con JWT `juan.espinoza`)

| Escaneo | Reportes |
|---------|----------|
| Antes | `security/zap/reports/zap-baseline-20261129_132955.*`, `zap-api-20261129_133116.*` |
| Después | `security/zap/reports/zap-baseline-20261129_133926.*`, `zap-api-20261129_134036.*` |

### Cambios aplicados en código
- Cabeceras HTTP en `SecurityConfig` (CSP, Permissions-Policy, COOP/COEP/CORP, X-Frame-Options, Referrer-Policy).
- Redirects seguros en `SwaggerPathConfig` (`/swagger-ui` → index; `/v3/api-docs/` → sin slash).
- Webjar `swagger-ui` 5.35.1 (DOMPurify 3.4.17) en `pom.xml`.
- Actuator: solo `health` + `prometheus`; `show-details: never`.

---

## Resumen cuantitativo

| Severidad | Antes | Después |
|-----------|------:|--------:|
| Alta | 1 | 0 |
| Media | 2 | 1* |
| Baja | 5 | 0** |
| Informativa / residual | 2 | 3*** |
| FAIL | 0 | 0 |
| PASS (baseline / API) | 60 / 117 | 64 / 118 |

\* Actuator health público (necesario para Render) — **aceptado en demo**.  
\*\* Los hallazgos bajos originales pasaron a PASS.  
\*\*\* Residuales de Swagger: `unsafe-eval` en CSP, timestamps en JS estático, Non-Storable Content / Modern Web App (informativos).

---

## Tabla para copiar/pegar — 4.2 Pruebas de seguridad (Tabla 15)

| ID | Herramienta | Hallazgo | Riesgo | Antes | Acción | Después |
|----|-------------|----------|--------|-------|--------|---------|
| H-01 | ZAP | Vulnerable JS Library: DOMPurify 3.2.4 en Swagger UI | Alto | Abierto | Webjar `swagger-ui` 5.35.1 (DOMPurify 3.4.17) | Corregido |
| H-02 | ZAP | Content Security Policy (CSP) Header Not Set | Medio | Abierto | CSP en `SecurityConfig.headers()` | Corregido |
| H-03 | ZAP | Spring Actuator Information Leak (`/actuator/health`) | Medio | Abierto | Exponer solo health/prometheus; `show-details: never` | Aceptado (demo) |
| H-04 | ZAP | Application Error Disclosure: `GET /swagger-ui` → 500 | Bajo | Abierto | Redirect 302 a `/swagger-ui/index.html` | Corregido |
| H-05 | ZAP | Cabeceras Cross-Origin faltantes (COEP/COOP/CORP) | Bajo | Abierto | COOP/COEP/CORP en Spring Security | Corregido |
| H-06 | ZAP | Permissions Policy Header Not Set | Bajo | Abierto | `Permissions-Policy` en `SecurityConfig` | Corregido |
| H-07 | ZAP | Timestamp Disclosure (Unix) en JS de Swagger UI | Bajo | Abierto | Ruido de librería estática; UI solo para demo | Aceptado (demo) |
| H-08 | ZAP | Server Error 500 en `GET /v3/api-docs/` | Bajo | Abierto | Redirect 302 a `/v3/api-docs` | Corregido |

---

## Tabla ampliada (plan `10-plan-seguridad.md` §2)

| ID | Herramienta | Hallazgo | Riesgo | URL / componente | Evidencia | Estado antes | Acción correctiva | Estado después | Responsable | Fecha |
|----|-------------|----------|--------|------------------|-----------|--------------|-------------------|----------------|-------------|-------|
| H-01 | ZAP | Vulnerable JS Library (DOMPurify) | Alto | `/swagger-ui/swagger-ui-bundle.js` | Antes 10003 → Después PASS | Abierto | `org.webjars:swagger-ui:5.35.1` | Corregido | Grupo | 29/11/2026 |
| H-02 | ZAP | CSP Header Not Set | Medio | `/swagger-ui/index.html` | Antes 10038 → Después PASS | Abierto | CSP en `SecurityConfig` | Corregido | Grupo | 29/11/2026 |
| H-03 | ZAP | Spring Actuator Information Leak | Medio | `/actuator/health` | API scan 40042 (persiste) | Abierto | Restringir exposure + show-details never | Aceptado (demo) | Grupo | 29/11/2026 |
| H-04 | ZAP | Application Error Disclosure | Bajo | `/swagger-ui` | Antes 90022 → Después PASS | Abierto | `SwaggerPathConfig` redirect | Corregido | Grupo | 29/11/2026 |
| H-05 | ZAP | Cross-Origin-* Policy Missing | Bajo | Swagger + api-docs | Antes 90004 → Después PASS | Abierto | COOP/COEP/CORP | Corregido | Grupo | 29/11/2026 |
| H-06 | ZAP | Permissions Policy Header Not Set | Bajo | Recursos Swagger | Antes 10063 → Después PASS | Abierto | Permissions-Policy | Corregido | Grupo | 29/11/2026 |
| H-07 | ZAP | Timestamp Disclosure - Unix | Bajo | `swagger-ui-standalone-preset.js` | 10096 residual | Abierto | Aceptar en demo | Aceptado (demo) | Grupo | 29/11/2026 |
| H-08 | ZAP | Server Error OpenAPI trailing slash | Bajo | `/v3/api-docs/` | Antes 100000 → Después PASS | Abierto | Redirect sin slash | Corregido | Grupo | 29/11/2026 |

### Residuales post-remedio (no bloquean entrega)

| Alerta ZAP | Severidad | Justificación |
|------------|-----------|---------------|
| CSP: script-src unsafe-eval | Bajo | Requerido por Swagger UI; en prod real deshabilitar Swagger |
| Non-Storable Content / Modern Web App | Info | Informativos de caché / SPA |
| Timestamp Disclosure | Bajo | Strings en JS empaquetado de Swagger |
| Spring Actuator health | Medio | Health check público de Render / orquestadores |

---

## Relación con OWASP Top 10 (2021)

| Hallazgo | Categoría | Resultado |
|----------|-----------|-----------|
| H-01 DOMPurify | A06 Componentes vulnerables | Corregido |
| H-02, H-04, H-05, H-06, H-08 | A05 Configuración incorrecta | Corregido |
| H-03 Actuator | A05 superficie de ataque | Aceptado (demo) |
| H-07 Timestamp JS | Informativo | Aceptado (demo) |

---

## Evidencias a adjuntar

1. Captura **antes**: `WARN-NEW: 8` (baseline) / `WARN-NEW: 3` (API).  
2. Captura **después**: `WARN-NEW: 4` (baseline, sin High/Medium de cabeceras/DOMPurify) / `WARN-NEW: 1` (solo Actuator).  
3. HTML: `zap-baseline-20261129_133926.html` y `zap-api-20261129_134036.html`.
