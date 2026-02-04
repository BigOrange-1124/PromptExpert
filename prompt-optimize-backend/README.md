# Prompt Optimizer - Backend

Spring Boot backend service for prompt optimization with AI integration.

## Prerequisites

- Java 17+
- Maven 3.8+

## Configuration

Configure API keys in `application.yml` or environment variables:

```yaml
ai:
  openai:
    api-key: ${OPENAI_API_KEY}
  anthropic:
    api-key: ${ANTHROPIC_API_KEY}
  google:
    api-key: ${GOOGLE_API_KEY}
```

Or set environment variables:

```bash
export OPENAI_API_KEY=your_key_here
export ANTHROPIC_API_KEY=your_key_here
export GOOGLE_API_KEY=your_key_here
```

## Build

```bash
mvn clean package
```

## Run

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080/api`

## API Endpoints

### Optimization

- `POST /api/optimize/prompt` - Optimize a prompt (non-streaming)
- `POST /api/optimize/prompt/stream` - Optimize a prompt (SSE streaming)
- `POST /api/optimize/iterate` - Iterate on an existing optimization

### Templates

- `GET /api/templates` - Get all templates
- `GET /api/templates/{id}` - Get specific template
- `GET /api/templates/type/{type}` - Get templates by type

### History

- `GET /api/history` - Get all optimization records
- `GET /api/history/{id}` - Get specific record
- `GET /api/history/chain/{chainId}` - Get version chain
- `DELETE /api/history/{id}` - Delete a record

### Models

- `GET /api/models` - Get all available models
- `GET /api/models/{id}` - Get specific model

## Features

- Support for OpenAI, Anthropic, and Google AI models
- In-memory data storage
- Template-based optimization
- Version tracking for iterations
- Streaming responses via SSE
- CORS configured for frontend integration
