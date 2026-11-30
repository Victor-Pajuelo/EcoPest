# Subir la entrega a GitHub

1. Abre tu copia local del repositorio en la rama que despliega Render. Ejecuta `git status` y guarda tus propios cambios antes de copiar la entrega.
2. Copia el contenido de esta carpeta a la raíz de tu copia local, incluidos `.gitignore` y `.dockerignore`. Conserva la carpeta `.git` de tu copia.
3. Si siguen presentes, retira los archivos antiguos de esta lista. Revisa la lista antes de eliminar cualquier archivo.
   - `compose.yaml`
   - `deploy/nginx.conf`
   - `ecopest/usuarios_roles_prueba.sql`
   - Los tres archivos del antiguo componente `ecopest-frontend/src/app/components/reportecomponent/` (.css, .html y .ts).
4. Ejecuta `git status --short` y `git diff`. Confirma que quedó un solo `Dockerfile` en la raíz, que el frontend apunta a `https://ecopest.onrender.com` y que la entrega no incluye credenciales.
5. Ejecuta `git add -A` y revisa `git diff --cached --stat` y `git diff --cached`. Después ejecuta `git commit -m "Actualiza la entrega final de EcoPest"` y `git push`.
6. En Render, conserva las variables actuales y revisa las de Gemini descritas en el README, en especial `GEMINI_MODEL` y `GEMINI_FALLBACK_MODEL`. Redespliega primero el backend y comprueba Swagger. Redespliega después el frontend y verifica el inicio de sesión, las listas y las fotos.
