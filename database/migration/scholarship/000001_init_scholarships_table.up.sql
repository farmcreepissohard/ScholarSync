CREATE TABLE scholarships(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    university VARCHAR(50) NOT NULL,
    nation VARCHAR(50) NOT NULL,
    rank VARCHAR(10) NOT NULL,
    specialization VARCHAR(50) NOT NULL,

    coverage_type TEXT,
    amount DOUBLE PRECISION NOT NULL,
    include_living BOOLEAN NOT NULL,

    min_gpa REAL NOT NULL,
    min_ielts REAL,
    required_exams TEXT[],

    deadline TIMESTAMPTZ NOT NULL,

    CONSTRAINT rank_check CHECK (rank IN ('BACHELOR', 'MASTER', 'DOCTOR'))
);