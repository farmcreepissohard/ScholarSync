ALTER TABLE scholarships
ADD COLUMN metadata JSONB DEFAULT '{}'::jsonb;