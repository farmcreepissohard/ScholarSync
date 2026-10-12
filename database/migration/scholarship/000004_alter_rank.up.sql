ALTER TABLE scholarships
DROP CONSTRAINT rank_check,
DROP COLUMN rank;

ALTER TABLE scholarships
ADD COLUMN ranks VARCHAR(20)[] NOT NULL DEFAULT '{}'::VARCHAR(20)[];

ALTER TABLE scholarships
ADD CONSTRAINT ranks_check CHECK (
    ranks <@ ARRAY['BACHELOR', 'MASTER', 'DOCTOR', 'POSTDOC', 'NON_DEGREE']::varchar[]
);