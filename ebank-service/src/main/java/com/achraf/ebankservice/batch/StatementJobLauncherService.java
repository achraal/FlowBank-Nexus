package com.achraf.ebankservice.batch;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatementJobLauncherService {

    private final JobLauncher jobLauncher;
    private final Job monthlyStatementJob;

    public JobExecution runForPeriod(String period) throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addString("period", period)
                // Permet de relancer le job pour le même mois sans JobInstanceAlreadyCompleteException
                .addLong("runId", System.currentTimeMillis())
                .toJobParameters();
        return jobLauncher.run(monthlyStatementJob, params);
    }
}
