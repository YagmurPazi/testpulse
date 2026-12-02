# 0014. Event time from CI

- Status: Accepted
- Date: 2026-12-02

## Context and problem statement

analysis-service dates every execution and status change with the time of its run, not with the time it processes
the event, so replaying the topic gives the same result ([ADR-0007](0007-flakiness-detection-and-test-status.md)).
Until now, that time was when ingestion-service stored the run.

That is right for runs that arrive as they happen, and wrong for everything that arrives in bulk: the GitHub importer
reads up to 20 past runs at once ([ADR-0012](0012-github-actions-importer.md)), and the seed uploads the demo in one go.
A week of this repository's CI history showed up as a single day in the trend, and a test that turned flaky last
Tuesday looked as if it had just happened.

## Considered options

1. Keep the time of storing
2. Read the time from the JUnit XML (`<testsuite timestamp>`)
3. Take the time from the CI system and carry it with the run

## Decision outcome

Chosen option: **3, the CI time, carried as `runAt`.**

- **GitHub importer:** the attempt's `run_started_at`. Each re-run attempt has its own, which keeps same-commit
  re-runs in their real order.
- **Upload API:** an optional `runAt` with an offset (`2026-11-25T14:19:00Z`). Without it, a run is dated when it is
  stored, as before.
- **Contract:** `TestRunIngested` gains the optional `runAt` (schema version 1, additive per
  [ADR-0005](0005-event-contracts-and-wire-format.md)); events written before read as dated when they were stored.
- **Validation:** a run more than five minutes in the future is rejected (`400`). Five minutes absorb ordinary clock
  differences between CI runners and TestPulse.
- **Demo:** each demo run says how long before the upload it happened, so the demo spans the last two weeks whenever
  it is seeded.

Why not 2: Surefire writes the timestamp without a time zone, so the same file means different instants on different
machines; and the files of one run carry many timestamps.

### Consequences

- Good: trends, "since" times and status histories show when things happened, also for imported history.
- Good: replaying the topic still gives the same statuses: the time is part of the event.
- Runs now arrive out of CI order (a late import of an older run). This is safe: evidence only counts after a test's
  last status change, so an older run is recorded but cannot overturn a later decision (tested).
- Imported history does not trigger notifications: changes older than 24 hours are not news
  ([ADR-0011](0011-notification-delivery.md)). This is intended, but it means the demo keeps one story within the last
  hours so that its e-mails appear.
- Bad: the importer depends on GitHub reporting `run_started_at`; without it a run falls back to the time of storing.
