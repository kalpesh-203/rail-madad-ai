CREATE EXTENSION IF NOT EXISTS vector;
CREATE TABLE ai_analysis(
 id BIGSERIAL PRIMARY KEY, complaint_id BIGINT NOT NULL UNIQUE REFERENCES complaints(id) ON DELETE CASCADE,
 language VARCHAR(20),predicted_category VARCHAR(100),predicted_subcategory VARCHAR(120),
 extracted_train_number VARCHAR(30),extracted_pnr VARCHAR(30),extracted_coach VARCHAR(20),extracted_berth VARCHAR(20),
 sentiment VARCHAR(30),safety_score DOUBLE PRECISION DEFAULT 0,urgency_score DOUBLE PRECISION DEFAULT 0,
 impact_score DOUBLE PRECISION DEFAULT 0,recurrence_score DOUBLE PRECISION DEFAULT 0,priority_score DOUBLE PRECISION DEFAULT 0,
 recommended_priority VARCHAR(30),duplicate_count INT DEFAULT 0,duplicate_of_id BIGINT,explanation TEXT,model_version VARCHAR(80),
 embedding VECTOR(32),created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_ai_embedding ON ai_analysis USING hnsw (embedding vector_cosine_ops);
CREATE TABLE routing_rules(
 id BIGSERIAL PRIMARY KEY,category VARCHAR(100) NOT NULL,subcategory VARCHAR(120),
 department_id BIGINT NOT NULL REFERENCES departments(id),priority INT NOT NULL DEFAULT 1,active BOOLEAN NOT NULL DEFAULT TRUE
);
