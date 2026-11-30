# Publicar esta versión en Render

## Preparar main

1. En tu copia local del repositorio, ejecuta git switch main y git status --short.
2. Copia esta carpeta siguiendo LEEME-GITHUB.md. Aplica también las eliminaciones indicadas allí y elimina cualquier resto del panel «Servicios conectados» si provienes de una rama intermedia.
3. Ejecuta git add -A, revisa git diff --cached --stat y git diff --cached. Crea el commit y ejecuta git push origin main. Guarda el SHA con git rev-parse HEAD.

## Comprobar el esquema antes de actualizar el backend

La versión 10A usa la relación ya presente entre `users.id_business_entity` y `business_entities.id_business_entity`. En la Raspberry se reutilizó el esquema existente. Antes de desplegar en Render, el responsable debe respaldar Supabase y ejecutar estas consultas de solo lectura en el SQL Editor de la base de destino:

```sql
SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'public'
  AND (table_name, column_name) IN (
      ('users', 'id_business_entity'),
      ('business_entities', 'id_business_entity')
  );

SELECT count(*) AS clientes_sin_empresa_valida
FROM public.users u
JOIN public.roles r ON r.id_role = u.id_role
LEFT JOIN public.business_entities e ON e.id_business_entity = u.id_business_entity
WHERE r.name = 'ROLE_CLIENTE' AND e.id_business_entity IS NULL;
```

1. Comprueba que la clave primaria de `business_entities` existe y es de tipo `bigint`. Si falta `users.id_business_entity`, ejecuta primero la consulta de columnas.
2. Si falta la columna de usuario o su clave foránea, ejecuta `ecopest/scripts/10a-empresa-usuario-postgresql.sql` en el SQL Editor de la base respaldada. El script conserva las asignaciones existentes y se puede ejecutar de nuevo. Si hay referencias inválidas, PostgreSQL revierte la transacción. Revisa esas filas con el responsable de datos antes de reintentar.
3. Ejecuta ambas consultas. Las cuentas CLIENTE sin empresa conservan un alcance de lectura vacío. Usa `datos-demo.sql` solo en una base local vacía. Después de desplegar la API, verifica el alcance con cuentas autorizadas de dos empresas antes de actualizar la web.

## Backend y frontend

1. En el Web Service de la API, verifica rama main, Docker y Dockerfile de la raíz. El contenedor escucha en PORT, que Render asigna. Conserva los valores actuales de Supabase y el secreto JWT únicamente en el panel de Render. Revisa estos nombres:
   - DATASOURCE_URL
   - DATASOURCE_USERNAME
   - DB_PASSWORD
   - JWT_SECRET
   - CORS_ALLOWED_ORIGINS
   - GEMINI_API_KEY (opcional para funciones de IA)
   - GEMINI_MODEL, GEMINI_FALLBACK_MODEL, GEMINI_MAX_PER_MINUTE y GEMINI_MAX_PER_DAY (opcionales)
2. En Deploys, selecciona Manual Deploy → Deploy latest commit. Comprueba el SHA, HTTP 200 en /api y /v3/api-docs, y login desde la aplicación.
3. En el Static Site, verifica rama main y Root Directory ecopest-frontend. Usa Node 22, build npm ci && npm run build, Publish Directory dist/ecopestFront/browser y una regla Rewrite de /* a /index.html. Conserva el origen público del Static Site en CORS_ALLOWED_ORIGINS del backend.
4. En Deploys del Static Site, selecciona Manual Deploy → Deploy latest commit. Comprueba el mismo SHA y abre /inicio, /dashboard y /terminos. El environment.ts de esta entrega apunta a https://ecopest.onrender.com y el build usa / como base.
5. Si el nuevo despliegue falla, revisa el log y usa Rollback al último deploy exitoso del servicio afectado.

Guías oficiales de [despliegue](https://render.com/docs/deploys) y [rewrites](https://render.com/docs/redirects-rewrites).

## Cambios frente a la copia de main 71f9ea7

- API pública de información en GET / y GET /api. Swagger documenta roles, entradas, ejemplos y códigos de respuesta.
- Angular incluye /terminos, enlaces a términos en los pies de portada y app, selector es-419/en-US en las pantallas principales, foco visible y etiquetas accesibles.
- Se retiró «Servicios conectados». Incidentes, evidencias y recomendaciones muestran la empresa cuando está disponible. El listado de evidencias muestra fotos de referencia acreditadas.
- Cambios previos de la entrega final en control de errores, dashboard, permisos del menú, formularios, listados, reportes e integraciones. La IA admite modelo de respaldo configurable.
- El backend limita las lecturas y reportes de CLIENTE a su empresa asignada. ADMIN, SUPERVISOR y TESTER gestionan todas las empresas. La escritura de usuarios y roles es exclusiva de ADMIN.
- La interfaz incorpora formatos, títulos y mensajes de servicios localizados en es-419/en-US. Los permisos de gestión en formularios, listados y menú coinciden con los de la API para ADMIN, SUPERVISOR y TESTER.
- El Dockerfile de la raíz conserva el contrato del Web Service. La Raspberry y la ejecución en Windows tienen su propia configuración.

## Contingencia manual

Render es el servicio principal. Si falla, comparte manualmente https://synctrix.com.pe/ecopest/ con el equipo. El Swagger de respaldo está en https://synctrix.com.pe/ecopest/backend/swagger-ui/index.html. La Raspberry usa su propia base PostgreSQL 17. Los datos y las cuentas pueden diferir de la instancia principal. Al recuperar Render, comunica el regreso y concilia manualmente los registros que se hayan creado durante la contingencia.

## Inventario de diferencias de archivos

Comparación con la copia local de main 71f9ea7, con saltos de línea normalizados.

```text
41 nuevos, 184 modificados, 6 retirados
AGREGADO LEEME-DEPLOY-RENDER.md
AGREGADO LEEME-GITHUB.md
AGREGADO ecopest-frontend/public/evidencias/CREDITOS.txt
AGREGADO ecopest-frontend/public/evidencias/cucaracha-1.jpg
AGREGADO ecopest-frontend/public/evidencias/hormiga-1.jpg
AGREGADO ecopest-frontend/public/evidencias/hormiga-2.jpg
AGREGADO ecopest-frontend/public/evidencias/mosca-1.jpg
AGREGADO ecopest-frontend/public/evidencias/mosca-2.jpg
AGREGADO ecopest-frontend/public/evidencias/polilla-1.jpg
AGREGADO ecopest-frontend/public/evidencias/rata-1.jpg
AGREGADO ecopest-frontend/public/evidencias/rata-2.jpg
AGREGADO ecopest-frontend/public/evidencias/rata-3.jpg
AGREGADO ecopest-frontend/public/plagas/cucaracha.jpg
AGREGADO ecopest-frontend/public/plagas/fuentes.json
AGREGADO ecopest-frontend/public/plagas/hormigas.jpg
AGREGADO ecopest-frontend/public/plagas/moscas.jpg
AGREGADO ecopest-frontend/public/plagas/polilla.jpg
AGREGADO ecopest-frontend/public/plagas/roedores.jpg
AGREGADO ecopest-frontend/scripts/check-translations.mjs
AGREGADO ecopest-frontend/scripts/probar-aceptacion.mjs
AGREGADO ecopest-frontend/src/app/app.spec.ts
AGREGADO ecopest-frontend/src/app/components/dashboardcomponent/dashboardcomponent.spec.ts
AGREGADO ecopest-frontend/src/app/components/graficoscomponent/graficoscomponent.spec.ts
AGREGADO ecopest-frontend/src/app/components/logincomponent/logincomponent.spec.ts
AGREGADO ecopest-frontend/src/app/guards/seguridadguard.spec.ts
AGREGADO ecopest-frontend/src/app/interceptors/authinterceptor.spec.ts
AGREGADO ecopest-frontend/src/app/services/calendar-header.ts
AGREGADO ecopest-frontend/src/app/services/english.ts
AGREGADO ecopest-frontend/src/app/services/language.ts
AGREGADO ecopest-frontend/src/app/services/localized-calendar.ts
AGREGADO ecopest-frontend/src/app/services/localized-chart.ts
AGREGADO ecopest-frontend/src/app/services/localized-title.ts
AGREGADO ecopest-frontend/src/app/services/loginservice.spec.ts
AGREGADO ecopest-frontend/src/app/services/reportservice.spec.ts
AGREGADO ecopest/scripts/10a-empresa-usuario-postgresql.sql
AGREGADO ecopest/scripts/probar-permisos.py
AGREGADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/ApiInfoController.java
AGREGADO ecopest/src/main/java/pe/edu/upc/ecopest/security/CompanyAccess.java
AGREGADO ecopest/src/test/java/pe/edu/upc/ecopest/clients/GeminiClientTest.java
AGREGADO ecopest/src/test/java/pe/edu/upc/ecopest/controllers/UserControllerTest.java
AGREGADO ecopest/src/test/java/pe/edu/upc/ecopest/servicesimplements/RecommendationServiceImplementTest.java
MODIFICADO README.md
MODIFICADO bdEcoPest.sql
MODIFICADO ecopest-frontend/package.json
MODIFICADO ecopest-frontend/src/app/app.config.ts
MODIFICADO ecopest-frontend/src/app/app.css
MODIFICADO ecopest-frontend/src/app/app.html
MODIFICADO ecopest-frontend/src/app/app.routes.ts
MODIFICADO ecopest-frontend/src/app/app.ts
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessinsertcomponent/businessinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessinsertcomponent/businessinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessinsertcomponent/businessinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businesslistcomponent/businesslistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businesslistcomponent/businesslistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businesslistcomponent/businesslistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessupdatecomponent/businessupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessupdatecomponent/businessupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessupdatecomponent/businessupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessviewcomponent/businessviewcomponent.css
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessviewcomponent/businessviewcomponent.html
MODIFICADO ecopest-frontend/src/app/components/businesscomponent/businessviewcomponent/businessviewcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/climacomponent/climacomponent.css
MODIFICADO ecopest-frontend/src/app/components/climacomponent/climacomponent.html
MODIFICADO ecopest-frontend/src/app/components/climacomponent/climacomponent.ts
MODIFICADO ecopest-frontend/src/app/components/confirmdialog/confirmdialog.ts
MODIFICADO ecopest-frontend/src/app/components/dashboardcomponent/dashboardcomponent.css
MODIFICADO ecopest-frontend/src/app/components/dashboardcomponent/dashboardcomponent.html
MODIFICADO ecopest-frontend/src/app/components/dashboardcomponent/dashboardcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceinsertcomponent/evidenceinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceinsertcomponent/evidenceinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceinsertcomponent/evidenceinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidencelistcomponent/evidencelistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidencelistcomponent/evidencelistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidencelistcomponent/evidencelistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceupdatecomponent/evidenceupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceupdatecomponent/evidenceupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceupdatecomponent/evidenceupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceviewcomponent/evidenceviewcomponent.css
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceviewcomponent/evidenceviewcomponent.html
MODIFICADO ecopest-frontend/src/app/components/evidencecomponent/evidenceviewcomponent/evidenceviewcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/graficoscomponent/graficoscomponent.css
MODIFICADO ecopest-frontend/src/app/components/graficoscomponent/graficoscomponent.html
MODIFICADO ecopest-frontend/src/app/components/graficoscomponent/graficoscomponent.ts
MODIFICADO ecopest-frontend/src/app/components/homecomponent/homecomponent.css
MODIFICADO ecopest-frontend/src/app/components/homecomponent/homecomponent.html
MODIFICADO ecopest-frontend/src/app/components/homecomponent/homecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentinsertcomponent/incidentinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentinsertcomponent/incidentinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentinsertcomponent/incidentinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentlistcomponent/incidentlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentlistcomponent/incidentlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentlistcomponent/incidentlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentupdatecomponent/incidentupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentupdatecomponent/incidentupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentupdatecomponent/incidentupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentviewcomponent/incidentviewcomponent.css
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentviewcomponent/incidentviewcomponent.html
MODIFICADO ecopest-frontend/src/app/components/incidentcomponent/incidentviewcomponent/incidentviewcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectioninsertcomponent/inspectioninsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectioninsertcomponent/inspectioninsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectioninsertcomponent/inspectioninsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionlistcomponent/inspectionlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionlistcomponent/inspectionlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionlistcomponent/inspectionlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionupdatecomponent/inspectionupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionupdatecomponent/inspectionupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/inspectioncomponent/inspectionupdatecomponent/inspectionupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/landingcomponent/landingcomponent.html
MODIFICADO ecopest-frontend/src/app/components/landingcomponent/landingcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/logincomponent/logincomponent.html
MODIFICADO ecopest-frontend/src/app/components/logincomponent/logincomponent.ts
MODIFICADO ecopest-frontend/src/app/components/menucomponent/menucomponent.css
MODIFICADO ecopest-frontend/src/app/components/menucomponent/menucomponent.html
MODIFICADO ecopest-frontend/src/app/components/menucomponent/menucomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestcatalogcomponent/pestcatalogcomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestcatalogcomponent/pestcatalogcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestidentifycomponent/pestidentifycomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestidentifycomponent/pestidentifycomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestidentifycomponent/pestidentifycomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestinsertcomponent/pestinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestinsertcomponent/pestinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestinsertcomponent/pestinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestlistcomponent/pestlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestlistcomponent/pestlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestlistcomponent/pestlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestupdatecomponent/pestupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestupdatecomponent/pestupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestupdatecomponent/pestupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestviewcomponent/pestviewcomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestviewcomponent/pestviewcomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/pestviewcomponent/pestviewcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/speciessearchcomponent/speciessearchcomponent.css
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/speciessearchcomponent/speciessearchcomponent.html
MODIFICADO ecopest-frontend/src/app/components/pestcomponent/speciessearchcomponent/speciessearchcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationbybusinesscomponent/recommendationbybusinesscomponent.html
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationbybusinesscomponent/recommendationbybusinesscomponent.ts
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationinsertcomponent/recommendationinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationinsertcomponent/recommendationinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationinsertcomponent/recommendationinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationlistcomponent/recommendationlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationlistcomponent/recommendationlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationlistcomponent/recommendationlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationupdatecomponent/recommendationupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationupdatecomponent/recommendationupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/recommendationcomponent/recommendationupdatecomponent/recommendationupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleinsertcomponent/roleinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleinsertcomponent/roleinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleinsertcomponent/roleinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/rolelistcomponent/rolelistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/rolelistcomponent/rolelistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/rolelistcomponent/rolelistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleupdatecomponent/roleupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleupdatecomponent/roleupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/rolecomponent/roleupdatecomponent/roleupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/terminoscomponent/terminoscomponent.html
MODIFICADO ecopest-frontend/src/app/components/terminoscomponent/terminoscomponent.ts
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userinsertcomponent/userinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userinsertcomponent/userinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userinsertcomponent/userinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userlistcomponent/userlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userlistcomponent/userlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userlistcomponent/userlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userprofilecomponent/userprofilecomponent.css
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userprofilecomponent/userprofilecomponent.html
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userprofilecomponent/userprofilecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userupdatecomponent/userupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userupdatecomponent/userupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/usercomponent/userupdatecomponent/userupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherinsertcomponent/weatherinsertcomponent.css
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherinsertcomponent/weatherinsertcomponent.html
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherinsertcomponent/weatherinsertcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherlistcomponent/weatherlistcomponent.css
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherlistcomponent/weatherlistcomponent.html
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherlistcomponent/weatherlistcomponent.ts
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherupdatecomponent/weatherupdatecomponent.css
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherupdatecomponent/weatherupdatecomponent.html
MODIFICADO ecopest-frontend/src/app/components/weathercomponent/weatherupdatecomponent/weatherupdatecomponent.ts
MODIFICADO ecopest-frontend/src/app/guards/seguridadguard.ts
MODIFICADO ecopest-frontend/src/app/interceptors/authinterceptor.ts
MODIFICADO ecopest-frontend/src/app/models/EvidenceDTO.ts
MODIFICADO ecopest-frontend/src/app/models/IncidentDTO.ts
MODIFICADO ecopest-frontend/src/app/models/RecommendationDTO.ts
MODIFICADO ecopest-frontend/src/app/services/loginservice.ts
MODIFICADO ecopest-frontend/src/app/services/paginadorespanol.ts
MODIFICADO ecopest-frontend/src/app/services/pestservice.ts
MODIFICADO ecopest-frontend/src/environments/environment.ts
MODIFICADO ecopest-frontend/src/index.html
MODIFICADO ecopest-frontend/src/material-theme.scss
MODIFICADO ecopest-frontend/src/styles.css
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/clients/GeminiClient.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/BusinessEntityController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/EvidenceController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/IncidentController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/InspectionController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/LoginController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/PestTypeController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/RecommendationController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/RoleController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/UserController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/controllers/WeatherDataController.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/dtos/EvidenceDTO.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/dtos/IncidentDTO.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/dtos/LoginRequestDTO.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/dtos/RecommendationDTO.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/dtos/UserDTO.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/exceptions/GlobalExceptionHandler.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IBusinessEntityRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IEvidenceRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IIncidentRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IInspectionRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IPestTypeRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IRecommendationRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/repositories/IWeatherDataRepository.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/security/SecurityConfig.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/BusinessEntityServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/EvidenceServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/IncidentServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/InspectionServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/PestTypeServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/RecommendationServiceImplement.java
MODIFICADO ecopest/src/main/java/pe/edu/upc/ecopest/servicesimplements/WeatherDataServiceImplement.java
MODIFICADO ecopest/src/main/resources/application.properties
MODIFICADO ecopest/src/test/java/pe/edu/upc/ecopest/controllers/LoginControllerTest.java
MODIFICADO ecopest/src/test/java/pe/edu/upc/ecopest/security/SecurityRulesTest.java
MODIFICADO ecopest/src/test/java/pe/edu/upc/ecopest/servicesimplements/WeatherDataServiceImplementTest.java
RETIRADO compose.yaml
RETIRADO deploy/nginx.conf
RETIRADO ecopest-frontend/src/app/components/reportecomponent/reportecomponent.css
RETIRADO ecopest-frontend/src/app/components/reportecomponent/reportecomponent.html
RETIRADO ecopest-frontend/src/app/components/reportecomponent/reportecomponent.ts
RETIRADO ecopest/usuarios_roles_prueba.sql
```
