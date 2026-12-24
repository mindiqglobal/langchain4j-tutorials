# SimpleRag with PostgreSQL + pgvector

The code is in `src/main/java/org/example/llm19/rag/pgvector/`. It works like `RAGInMemoryMain`, but the vectors
are stored in a **PostgreSQL database** (with the pgvector extension) instead of a JSON file.

## What changes compared with RAGInMemoryMain?

| | SimpleRagApp | PgVectorRagApp |
|---|---|---|
| Embedding store | `InMemoryEmbeddingStore` | `PgVectorEmbeddingStore` |
| Where vectors live | Java memory, saved to `target/embedding-store.json` | Rows in the PostgreSQL table `pdf_chunks` |
| How search works | Java loops over every vector | SQL: `ORDER BY embedding <=> question_vector` |
| Survives restarts | Through the JSON file | Yes, it's a database |
| Shared by several app instances | No | Yes |
| Retriever, AI Service, DeepSeek, memory | — | **Identical** |

Both stores implement the same `EmbeddingStore` interface. That's why changing the store
needs only one changed line in the app:
```java
EmbeddingStore<TextSegment> store = RAGPGVectorConfig.loadPgVectorEmbeddingStore();
```

## How to run

**1. Start PostgreSQL with pgvector** (choose one):
```bash
# a) with Docker Compose (if installed:  brew install docker-compose)
docker compose up -d

# b) with plain Docker
docker run -d --name rag-pgvector -e POSTGRES_USER=rag -e POSTGRES_PASSWORD=rag \
  -e POSTGRES_DB=ragdb -p 5432:5432 -v rag_pgdata:/var/lib/postgresql/data pgvector/pgvector:pg16
```
On this Mac Docker runs through Colima. If Docker says "Cannot connect to the Docker daemon", run `colima start` first.

**2. Chat with the PDF:**
```bash
export DEEPSEEK_API_KEY=sk-...
mvn -q compile exec:java -Dexec.mainClass=org.example.llm19.rag.pgvector.RAGPGVectorMain
```

The first run indexes the PDF (32 chunks → 32 rows). Later runs find the rows and skip indexing.

## Explore with SQL yourself
```bash
docker exec -it rag-pgvector psql -U rag -d ragdb
```
```sql
\d pdf_chunks                                         -- the table LangChain4j created
SELECT count(*) FROM pdf_chunks;                      -- 32
SELECT left(text, 80), metadata->>'index' FROM pdf_chunks LIMIT 5;
SELECT vector_dims(embedding) FROM pdf_chunks LIMIT 1; -- 384
```

### The table
| Column | Type | Contents |
|---|---|---|
| `embedding_id` | uuid | Unique id of the chunk |
| `embedding` | vector(384) | The 384 numbers from AllMiniLmL6V2 |
| `text` | text | The original chunk text (what DeepSeek reads) |
| `metadata` | json | `file_name`, `index` (chunk number), folder path |

### The similarity operator
pgvector adds distance operators to SQL:
- `<=>` cosine distance (0 = same direction). **LangChain4j uses this one.**
- `<->` Euclidean (L2) distance
- `<#>` negative inner product

LangChain4j converts the distance to a 0–1 score with `(2 - distance) / 2`. That is the same scale as the
in-memory store, so `RagConfig.MIN_SCORE = 0.62` works unchanged. Example results from this PDF:
on-topic "How does chat memory work?" → **0.750**, off-topic "capital of France?" → at most **0.541**.

## Reset / re-index
```bash
docker compose down -v                                     # if you used compose
docker rm -f rag-pgvector && docker volume rm rag_pgdata   # if you used plain docker
```
Re-index whenever you change the PDF, the chunk size or the embedding model. If you change the
embedding model, also change `VECTOR_DIMENSION` in `RAGPGVectorConfig`.

## Going further (production notes)
- **Index for speed:** with thousands of chunks or more, add an approximate-nearest-neighbour index
  (`CREATE INDEX ON pdf_chunks USING hnsw (embedding vector_cosine_ops);`). With 32 rows an exact scan is instant.
- **Metadata filtering:** search only some documents, e.g. `metadataKey("file_name").isEqualTo("x.pdf")` in the retriever's `filter(...)`.
- **On AWS:** Amazon RDS for PostgreSQL supports pgvector (`CREATE EXTENSION vector;`). Only `PGVECTOR_HOST`,
  the user and the password change; keep the password in Secrets Manager.

## VM Options
- Add VM Options as "-Duser.timezone=Asia/Kolkata -Duser.timezone=UTC"
