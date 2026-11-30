# EcoPest

Sistema de gestión preventiva de plagas del curso Arquitectura de Aplicaciones Web (UPC). Registra empresas, inspecciones, incidentes, evidencias, recomendaciones y datos del clima.

- Frontend Angular en `ecopest-frontend/`.
- API REST Spring Boot con Java 21 en `ecopest/`. La autenticación usa JWT.
- PostgreSQL en Supabase para el despliegue principal. El `Dockerfile` de la raíz empaqueta la API.

## Despliegues

- Principal en Render. API en https://ecopest.onrender.com y Swagger en https://ecopest.onrender.com/swagger-ui/index.html. El backend se despliega como Web Service con Docker y el frontend como Static Site.
- Respaldo en Raspberry. Aplicación en https://synctrix.com.pe/ecopest/ y Swagger en https://synctrix.com.pe/ecopest/backend/swagger-ui/index.html.

Para el Static Site, con la raíz del repositorio como directorio de trabajo, el comando de compilación es `cd ecopest-frontend && npm ci && npm run build`. El directorio de publicación es `ecopest-frontend/dist/ecopestFront/browser`. Conserva la regla de reescritura de `/*` a `/index.html` para que rutas como `/dashboard` funcionen al abrirlas directamente.

## Roles

- ADMIN administra usuarios, roles y empresas, y puede gestionar los registros.
- SUPERVISOR registra y actualiza inspecciones, incidentes, evidencias y recomendaciones. Puede usar las funciones de IA.
- TESTER y CLIENTE consultan los módulos operativos.

## Variables del backend

- Base de datos: `DATASOURCE_URL`, `DATASOURCE_USERNAME`, `DB_PASSWORD`.
- Acceso: `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`.
- Puerto en Render: `PORT`.
- IA opcional: `GEMINI_API_KEY`, `GEMINI_MODEL`, `GEMINI_FALLBACK_MODEL`, `GEMINI_MAX_PER_MINUTE`, `GEMINI_MAX_PER_DAY`.

Las fotos de referencia de evidencias y sus créditos están en `ecopest-frontend/public/evidencias/`. La aplicación usa Open-Meteo y MET Norway para el clima, iNaturalist para especies y Gemini para las funciones de IA.

## Pruebas

Con Java 21 y Maven, ejecuta `mvn test` desde `ecopest/`. Con Node 22, entra a `ecopest-frontend/` y ejecuta `npm ci`, `npx ng build` y `npx ng test --watch=false`. Para ensayar el flujo completo con PostgreSQL local y usuarios de demostración, usa la versión «2 - Para correr en local».
