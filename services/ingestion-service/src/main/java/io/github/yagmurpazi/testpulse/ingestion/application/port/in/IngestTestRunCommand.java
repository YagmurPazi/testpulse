package io.github.yagmurpazi.testpulse.ingestion.application.port.in;

import io.github.yagmurpazi.testpulse.ingestion.domain.CommitSha;
import io.github.yagmurpazi.testpulse.ingestion.domain.RunIdentity;
import io.github.yagmurpazi.testpulse.ingestion.domain.TestCaseResult;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Input of {@link IngestTestRunUseCase}: a parsed CI run, not yet stored.
 *
 * @param runAt when the run happened in CI, or {@code null} if unknown
 */
public record IngestTestRunCommand(
        RunIdentity identity,
        CommitSha commitSha,
        String branch,
        List<TestCaseResult> results,
        Instant runAt) {

    public IngestTestRunCommand {
        Objects.requireNonNull(identity, "identity");
        Objects.requireNonNull(commitSha, "commitSha");
        Objects.requireNonNull(branch, "branch");
        results = List.copyOf(results);
    }

    /** A run whose CI time is unknown: it is dated when it is stored. */
    public IngestTestRunCommand(RunIdentity identity, CommitSha commitSha, String branch,
            List<TestCaseResult> results) {
        this(identity, commitSha, branch, results, null);
    }
}
