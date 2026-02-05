# Sistema de Gerenciamento de Artistas e Álbuns

Sistema fullstack para gerenciamento de artistas musicais e seus álbuns, com upload de capas e notificações em tempo real.

## Stack Tecnológica

| Camada | Tecnologia |
|--------|------------|
| Backend | Spring Boot 3.5 + Java 17 |
| Frontend | React 19 + TypeScript + Tailwind CSS |
| Banco de Dados | PostgreSQL 16 |
| Object Storage | MinIO |
| Infraestrutura | Docker Compose |

## Requisitos

- Docker e Docker Compose
- Node.js 20+ (para desenvolvimento local do frontend)
- Java 17+ (para desenvolvimento local do backend)

## Como Executar

### Com Docker Compose (Recomendado)

```bash
docker-compose up --build
```

Aguarde todos os serviços iniciarem. A aplicação estará disponível em:

- **Frontend:** http://localhost:3000
- **Backend API:** http://localhost:8080
- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **MinIO Console:** http://localhost:9001

### Credenciais de Acesso

| Serviço | Usuário | Senha |
|---------|---------|-------|
| Aplicação | admin | admin123 |
| MinIO Console | minioadmin | minioadmin |
| PostgreSQL | app | dev123 |

## Desenvolvimento Local

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Estrutura do Projeto

```
projeto-taunay/
├── backend/
│   ├── src/main/java/com/taunay/
│   │   ├── config/         # Configurações (Security, CORS, MinIO, WebSocket)
│   │   ├── controller/     # Endpoints REST
│   │   ├── dto/            # Request/Response DTOs
│   │   ├── exception/      # Tratamento de erros
│   │   ├── model/          # Entidades JPA
│   │   ├── repository/     # Repositórios Spring Data
│   │   ├── security/       # JWT e Rate Limiting
│   │   └── service/        # Lógica de negócio
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/   # Flyway migrations
├── frontend/
│   └── src/
│       ├── components/     # Componentes React
│       ├── hooks/          # Custom hooks
│       ├── pages/          # Páginas da aplicação
│       ├── services/       # API facades
│       ├── store/          # Estado (BehaviorSubject)
│       └── types/          # Tipagens TypeScript
└── docker-compose.yml
```

## Funcionalidades

### Autenticação
- Login com JWT (access token + refresh token)
- Access token expira em 5 minutos
- Refresh automático do token

### Gestão de Artistas
- CRUD completo
- Busca por nome
- Ordenação A-Z / Z-A
- Paginação

### Gestão de Álbuns
- CRUD completo vinculado ao artista
- Upload de múltiplas capas
- Imagens armazenadas no MinIO
- URLs pré-assinadas com expiração de 30 minutos

### Funcionalidades Avançadas
- **Rate Limiting:** 10 requisições por minuto por usuário
- **WebSocket:** Notificações em tempo real de novos álbuns
- **Health Checks:** Endpoints `/actuator/health/liveness` e `/actuator/health/readiness`
- **Sync de Regionais:** Sincronização com API externa

## API Endpoints

### Autenticação
- `POST /api/v1/auth/login` - Login
- `POST /api/v1/auth/refresh` - Renovar token

### Artistas
- `GET /api/v1/artistas` - Listar (paginado, filtro por nome)
- `GET /api/v1/artistas/{id}` - Buscar por ID
- `POST /api/v1/artistas` - Criar
- `PUT /api/v1/artistas/{id}` - Atualizar
- `DELETE /api/v1/artistas/{id}` - Remover

### Álbuns
- `GET /api/v1/artistas/{artistaId}/albuns` - Listar álbuns do artista
- `GET /api/v1/albuns/{id}` - Buscar por ID
- `POST /api/v1/artistas/{artistaId}/albuns` - Criar
- `PUT /api/v1/albuns/{id}` - Atualizar
- `DELETE /api/v1/albuns/{id}` - Remover
- `POST /api/v1/albuns/{albumId}/imagens` - Upload de capa
- `DELETE /api/v1/albuns/{albumId}/imagens/{imagemId}` - Remover capa

### Regionais
- `GET /api/v1/regionais` - Listar ativos
- `POST /api/v1/regionais/sync` - Sincronizar com API externa

## Modelo de Dados

```
usuario (autenticação)
├── id, username, password, created_at

artista
├── id, nome, created_at, updated_at
└── 1:N → album

album
├── id, nome, artista_id, ano_lancamento, created_at, updated_at
└── 1:N → album_imagem

album_imagem
├── id, album_id, object_key, nome_original, content_type, created_at

regional (sync externo)
├── id, id_externo, nome, ativo, created_at, updated_at
```

## Decisões Técnicas

1. **JWT em memória:** Tokens armazenados em memória no frontend (não localStorage) por segurança
2. **Flyway:** Migrations versionadas para controle do schema
3. **BehaviorSubject:** Gerenciamento de estado reativo no frontend
4. **Lazy Loading:** Rotas carregadas sob demanda
5. **Presigned URLs:** Acesso direto às imagens no MinIO sem passar pelo backend
6. **Soft Delete:** Regionais são inativados, não deletados

## Testes

```bash
# Backend
cd backend
./mvnw test

# Frontend
cd frontend
npm test
```
