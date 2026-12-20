# AI Knowledge Workspace — Java backend

Replace the original backend folder after backing it up. Java 21 and Maven required. From backend run `mvn clean spring-boot:run`. Default H2 file database is created in data/. No Docker required. Open http://localhost:8080/api/swagger-ui.html or /api/health. Empty database initially.

PowerShell: `$env:GEMINI_API_KEY="your-key"` before starting enables Gemini answers. Set GEMINI_CHAT_MODEL and GEMINI_EMBEDDING_MODEL to models available to your key. Optional QDRANT_URL (HTTP endpoint, e.g. http://localhost:6333) and QDRANT_API_KEY enable Qdrant indexing/search on new uploads. Use a fresh collection and re-upload existing documents when enabling/changing embedding models. Without Qdrant search is lexical, not semantic. Without Gemini chat returns excerpts, not generated answers. External calls are not tested. Qdrant and SQL writes are not atomic; failed uploads may leave orphan vectors.

For PostgreSQL set SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD. Create database first.

Local-only development defaults: binds to loopback; authentication optional for existing UI. Register/login endpoints issue 15-minute JWTs. REQUIRE_AUTH=true enables authentication, JWT_SECRET must be at least 32 UTF-8 bytes for stable tokens. Shared workspace access is not tenant-isolated; do not expose publicly. No refresh tokens or admin provisioning implemented. Redis not used. Code explorer omitted (not necessary for backend functionality). Angular needs proxy /api to http://localhost:8080 and its missing chat component implemented separately. React demo must be redirected away from Node server if used.

Smoke test: GET /api/health; POST /api/workspaces with JSON {"name":"Test","tags":[]}; upload a TXT file using multipart fields workspaceId and files; GET /api/search?q=word; POST /api/chat/query with workspaceId, query, topK.

Validation: archive integrity and source review only; Maven unavailable in generation environment, so compilation and runtime not verified.
