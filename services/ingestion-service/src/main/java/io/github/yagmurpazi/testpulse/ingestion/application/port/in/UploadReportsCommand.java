package io.github.yagmurpazi.testpulse.ingestion.application.port.in;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Raw input of an upload: report files plus the CI metadata the client sent. Validated by the use case.
 *
 * @param externalRunId CI run identifier, or {@code null} to derive one from the report contents
 * @param runAt         when the run happened in CI, or {@code null} if unknown
 */
public record UploadReportsCommand(
        String repository,
        String commitSha,
        String branch,
        String externalRunId,
        int attempt,
        List<ReportFile> reports,
        Instant runAt) {

    public UploadReportsCommand {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(commitSha, "commitSha");
        Objects.requireNonNull(branch, "branch");
        reports = List.copyOf(reports);
    }

    /** Reports of a run whose CI time is unknown. */
    public UploadReportsCommand(String repository, String commitSha, String branch, String externalRunId, int attempt,
            List<ReportFile> reports) {
        this(repository, commitSha, branch, externalRunId, attempt, reports, null);
    }
}
