-- When the run happened in CI, which dates its executions in analysis-service (ADR-0014).
-- Runs stored before this was known keep the time they were stored.
ALTER TABLE test_run ADD COLUMN run_at TIMESTAMPTZ;
UPDATE test_run SET run_at = ingested_at;
ALTER TABLE test_run ALTER COLUMN run_at SET NOT NULL;
