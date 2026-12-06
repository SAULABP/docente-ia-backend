# docente-ia-backend

API de Docente IA, una herramienta de apoyo para docentes de Comunicación de secundaria. El docente sube la foto de un ensayo o lo importa desde Google Drive, y el sistema transcribe el texto, propone una nota con criterios y redacta una retroalimentación que el docente revisa y corrige antes de darla por buena.

Lo desarrollé para una docente de Comunicación de secundaria, para reducir el tiempo que le toma corregir ensayos. La idea no es que la IA ponga la nota, sino darle un primer borrador que pueda ajustar.

El frontend está en [docente-ia-frontend](https://github.com/SAULABP/docente-ia-frontend).

## Cómo funciona la evaluación

1. El trabajo llega como imagen: subida directamente o descargada de una carpeta de Google Drive.
2. Se envía a Gemini 2.5 Flash junto con un prompt que exige responder solo con JSON: texto transcrito, nota de 0 a 20, cinco criterios (ortografía, coherencia, argumentación, redacción y creatividad), fortalezas, aspectos por mejorar y un párrafo de retroalimentación.
3. La respuesta se interpreta y se guarda como una `Evaluacion` asociada al trabajo.
4. El docente puede editar la nota, los criterios y los comentarios. Lo que guarda reemplaza la propuesta de la IA.

Algunos problemas que tuve que resolver en el camino:

- **Gemini se satura.** Ante errores 500 o 503 la petición se reintenta hasta tres veces, con una espera que crece en cada intento. Si aun así falla, se devuelve una evaluación vacía con un aviso para reintentar, en lugar de romper el flujo.
- **Respuestas con formato de más.** Aunque el prompt lo prohíbe, a veces el modelo envuelve el JSON en bloques de código. Antes de parsear se limpian esos marcadores.
- **Tokens de Google que vencen.** Drive se conecta con OAuth 2.0 en modo *offline* para obtener un refresh token. Si una llamada devuelve 401, se renueva el access token y se reintenta.
- **Consultas N+1.** El listado de trabajos traía el curso y la evaluación con una consulta extra por fila; lo resolví con `LEFT JOIN FETCH`.

## Otras funciones

- Importación de los archivos de una carpeta de Drive como trabajos de un curso, sin duplicar los que ya existen.
- Dashboard con trabajos pendientes y procesados, promedio general, distribución de notas y rendimiento por curso.
- Exportación del listado de trabajos a Excel (Apache POI) y a PDF (OpenPDF).
- Al arrancar con la base vacía, se cargan cursos y trabajos de ejemplo con nombres ficticios para poder probar el sistema.

## Limitaciones actuales

- La evaluación desde Drive solo acepta imágenes. Los PDF y documentos de Word todavía no se procesan.
- Los criterios son fijos; aún no se pueden configurar con la rúbrica de cada docente.

## Stack

Java 21 · Spring Boot 3.5 · Spring Security · Spring Data JPA · PostgreSQL · JJWT · Google Drive API · Gemini API · Apache POI · OpenPDF · Docker

## Endpoints principales

| Ruta | Descripción |
|---|---|
| `POST /api/auth/login`, `/api/auth/registro` | Autenticación |
| `GET /api/trabajos` | Listado de trabajos |
| `GET` / `PUT /api/trabajos/{id}/evaluacion` | Obtener (o generar) y editar la evaluación |
| `POST /api/trabajos/{id}/imagen` | Subir la foto del ensayo |
| `/api/drive/...` | Conexión con Google Drive, carpetas, importación |
| `GET /api/export/excel`, `/api/export/pdf` | Exportación |
| `GET /api/cursos`, `/api/dashboard` | Cursos y métricas |

## Correrlo en local

Requisitos: Java 21 y Docker (para la base de datos).

```bash
docker compose up -d          # PostgreSQL en el puerto 5433
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`.

| Variable | Descripción |
|---|---|
| `SPRING_DATASOURCE_URL` | Por defecto `jdbc:postgresql://localhost:5433/docente_ia` |
| `SPRING_DATASOURCE_USERNAME` | Por defecto `docente` |
| `SPRING_DATASOURCE_PASSWORD` | La del `docker-compose.yml` en local |
| `JWT_SECRET` | Al menos 32 caracteres |
| `GEMINI_API_KEY` | Clave de Google AI Studio |
| `GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET` | Credenciales OAuth de Google Cloud |
| `GOOGLE_REDIRECT_URI` | Por defecto `http://localhost:8080/api/drive/callback` |
| `FRONTEND_URL` | Por defecto `http://localhost:5173` |
