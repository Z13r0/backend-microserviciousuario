# Backend · Cine & Teatro

Repositorio **solo de backend**. El frontend (React + Vite) vive en su propio repositorio y se publica en S3, no en Docker.

## Contenido
| Carpeta / archivo | Qué es | Puerto |
|---|---|---|
| `usuarios/` | Microservicio de usuarios (Spring Boot, JWT RS256, BCrypt, MySQL) | 8081 (interno) |
| `gateway/` | API Gateway (Spring Cloud Gateway): rutas + CORS | 8080 (público) |
| `sql/` | Script opcional para MySQL local sin Docker | — |
| `compose.yaml` | MySQL + usuarios + gateway | — |
| `.env.example` | Variables del servidor (copiar a `.env`) | — |

Contenido (8082) y Comunidad (8084 por defecto) son de otros integrantes; el gateway ya tiene sus rutas y solo hay que apuntar sus URLs (`CONTENIDO_URL`, `COMUNIDAD_URL`).

## Rutas del gateway
| Prefijo | Destino |
|---|---|
| `/api/auth/**`, `/api/usuarios/**` | usuarios (`USUARIOS_URL`) |
| `/api/v1/contenidos/**` | contenido (`CONTENIDO_URL`) |
| `/api/v1/comunidad/**` | comunidad (`COMUNIDAD_URL`) |
| `/api/entradas/**` | entradas (reservada, `ENTRADAS_URL`) |

CORS: métodos `GET, POST, PUT, PATCH, DELETE, OPTIONS`; headers `Content-Type, Authorization, Idempotency-Key, X-Requested-With`. Orígenes permitidos en `FRONTEND_ORIGINS`.

## Ejecutar en IntelliJ (sin Docker)
1. Abrir `usuarios/` como proyecto Maven (JDK 17+) y ejecutar `UsuariosApplication` → http://localhost:8081 (perfil `h2`, base en memoria). Admin: `admin@duocuc.cl` / `Admin1234!`.
2. Abrir `gateway/` y ejecutar `GatewayApplication` → http://localhost:8080.
3. Probar: `curl http://localhost:8080/api/auth/jwks`.

## Ejecutar con Docker Compose
    cp .env.example .env        # cambiar TODAS las claves
    docker compose up --build -d
    docker compose ps
    curl http://localhost:8080/api/auth/jwks
Detener: `docker compose down` (conserva datos). `docker compose down -v` borra la base de datos y las claves JWT.

## Variables (`.env`)
| Variable | Para qué |
|---|---|
| `DB_PASSWORD`, `DB_ROOT_PASSWORD` | Claves de MySQL |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin inicial |
| `FRONTEND_ORIGINS` | Origen(es) del frontend permitidos por CORS, **exactos y sin "/" final**, separados por coma |
| `GATEWAY_PORT` | Puerto publicado del gateway (8080) |
| `CONTENIDO_URL`, `COMUNIDAD_URL` | URLs internas de los otros microservicios |

## Despliegue del backend en EC2
1. Instancia Amazon Linux 2023, ≥ 4 GiB RAM. Security group de entrada: SSH 22 desde "My IP" y TCP 8080 (el gateway). **No abrir 8081 ni 3306.**
2. `ssh -i "clave.pem" ec2-user@IP_PUBLICA`
3. Instalar:
       sudo dnf update -y
       sudo dnf install -y docker git
       sudo systemctl enable --now docker
       sudo usermod -aG docker ec2-user      # salir y volver a entrar
       mkdir -p ~/.docker/cli-plugins
       curl -SL https://github.com/docker/compose/releases/latest/download/docker-compose-linux-x86_64 -o ~/.docker/cli-plugins/docker-compose
       chmod +x ~/.docker/cli-plugins/docker-compose
4. `git clone <este repositorio>` → `cp .env.example .env && nano .env` → `docker compose up --build -d`.
5. Probar: `curl http://localhost:8080/api/auth/jwks`.

## Frontend en S3 (referencia)
El frontend se compila con `npm run build` usando `VITE_API_URL=http://IP_PUBLICA:8080` (URL del gateway **sin** `/api`) y se sube el contenido de `dist/` a un bucket S3 con hosting estático. Luego `FRONTEND_ORIGINS` debe ser el origen exacto del sitio (por ejemplo `http://MI-BUCKET.s3-website-us-east-1.amazonaws.com`). Si el sitio se sirve por HTTPS (CloudFront), el gateway también debe ser HTTPS, o el navegador bloqueará las llamadas.

## Seguridad
JWT RS256 (access 1 h, refresh 7 días), BCrypt, API stateless, roles ADMIN/USER. Los demás microservicios pueden validar tokens con la clave pública en `/api/auth/jwks`. El archivo `.env` nunca se sube a Git.
