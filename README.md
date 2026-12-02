# BIONODO – Backend

Backend de **BIONODO**, una plataforma web que conecta las plantas del campus de la Universidad de Cundinamarca, sede Fusagasugá, con fichas digitales a las que se accede escaneando un código QR instalado junto a cada planta. Al escanear un nodo, el usuario lo desbloquea, acumula progreso y obtiene insignias.

Proyecto de opción de grado de Ingeniería de Sistemas y Computación, presentado en el FLISOL y orientado al semillero de investigación de Zootecnia.

Frontend: [BIONODO-FRONT](https://github.com/Jmau09/BIONODO-FRONT)

## Tecnologías

- Java 17, Spring Boot 3.5, Maven
- Spring Data JPA, Spring Security (cifrado de contraseñas)
- PostgreSQL 17
- Cloudinary (almacenamiento de imágenes)
- Docker y Render (despliegue)

## Arquitectura

Tres microservicios con arquitectura limpia (dominio, casos de uso, gateways e infraestructura):

| Servicio | Responsabilidad |
|---|---|
| `Users_Service` | Registro, autenticación y administradores |
| `Catalogo_Service` | Plantas, nodos, insignias e imágenes |
| `Progress_Service` | Nodos desbloqueados e insignias obtenidas por cada usuario |

Los tres comparten una base de datos PostgreSQL.

## Ejecución local

Requisitos: JDK 17, Maven y una base de datos PostgreSQL.

Cada servicio lee su configuración de variables de entorno:

```
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bionodo
SPRING_DATASOURCE_USERNAME=...
SPRING_DATASOURCE_PASSWORD=...
```

`Catalogo_Service` necesita además `STORAGE_PROVIDER`, `FILE_UPLOAD_DIR` y `CLOUDINARY_URL` (ver `Catalogo_Service/cloudinary-local.example.ps1`). `Progress_Service` necesita `CATALOGO_SERVICE_URL`.

```
cd Users_Service
mvn spring-boot:run
```

## Despliegue

El archivo `render-backend.yaml` es un blueprint de Render que crea los tres servicios (contenedores Docker) y la base de datos. Cada commit en la rama principal se redespliega automáticamente.

## Licencia

Software libre bajo la [GNU General Public License v3.0](LICENSE). Puedes usar, estudiar, modificar y redistribuir este código; las versiones modificadas que se distribuyan deben publicarse bajo la misma licencia.

Copyright (C) 2026 Juan Mauricio Bautista Ricardo
