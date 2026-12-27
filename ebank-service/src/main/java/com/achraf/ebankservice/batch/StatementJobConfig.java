package com.achraf.ebankservice.batch;

import com.achraf.ebankservice.entities.AccountOperation;
import com.achraf.ebankservice.entities.BankAccount;
import com.achraf.ebankservice.entities.BankStatement;
import com.achraf.ebankservice.entities.BankStatementLine;
import com.achraf.ebankservice.entities.OperationType;
import com.achraf.ebankservice.repository.AccountOperationRepository;
import com.achraf.ebankservice.repository.BankAccountRepository;
import com.achraf.ebankservice.repository.BankStatementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class StatementJobConfig {

    private final BankAccountRepository bankAccountRepository;
    private final AccountOperationRepository operationRepository;
    private final BankStatementRepository statementRepository;

    @Bean
    public Job monthlyStatementJob(JobRepository jobRepository, Step monthlyStatementStep) {
        return new JobBuilder("monthlyStatementJob", jobRepository)
                .start(monthlyStatementStep)
                .build();
    }

    @Bean
    public Step monthlyStatementStep(
            JobRepository jobRepository,
            ItemReader<BankAccount> statementAccountReader,
            ItemProcessor<BankAccount, BankStatement> statementProcessor,
            ItemWriter<BankStatement> statementWriter
    ) {
        return new StepBuilder("monthlyStatementStep", jobRepository)
                .<BankAccount, BankStatement>chunk(10)
                .reader(statementAccountReader)
                .processor(statementProcessor)
                .writer(statementWriter)
                .build();
    }

    /**
     * ItemReader : récupère uniquement les comptes ayant au moins une opération sur le mois passé en paramètre.
     */
    @Bean
    @StepScope
    public ListItemReader<BankAccount> statementAccountReader(
            @Value("#{jobParameters['period']}") String period
    ) {
        YearMonth ym = YearMonth.parse(period);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();

        List<BankAccount> activeAccounts = bankAccountRepository.findAll().stream()
                .filter(acc -> !operationRepository
                        .findByBankAccountIdAndOperationDateGreaterThanEqualAndOperationDateLessThanOrderByOperationDateAsc(
                                acc.getId(), start, end)
                        .isEmpty())
                .toList();

        log.info("Spring Batch [{}] : {} compte(s) avec au moins une opération.", period, activeAccounts.size());
        return new ListItemReader<>(activeAccounts);
    }

    /**
     * ItemProcessor : calcule les soldes d'ouverture/clôture, totaux débits/crédits et prépare le relevé.
     */
    @Bean
    @StepScope
    public ItemProcessor<BankAccount, BankStatement> statementProcessor(
            @Value("#{jobParameters['period']}") String period
    ) {
        YearMonth ym = YearMonth.parse(period);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();

        return account -> {
            List<AccountOperation> ops = operationRepository
                    .findByBankAccountIdAndOperationDateGreaterThanEqualAndOperationDateLessThanOrderByOperationDateAsc(
                            account.getId(), start, end);

            if (ops.isEmpty()) {
                return null;
            }

            BigDecimal totalDebit = BigDecimal.ZERO;
            BigDecimal totalCredit = BigDecimal.ZERO;

            for (AccountOperation op : ops) {
                BigDecimal amt = op.getAmount();
                if (op.getType() == OperationType.DEBIT) {
                    totalDebit = totalDebit.add(amt);
                } else {
                    totalCredit = totalCredit.add(amt);
                }
            }

            BigDecimal closingBalance = BigDecimal.valueOf(account.getBalance());
            BigDecimal netChange = totalCredit.subtract(totalDebit);
            BigDecimal openingBalance = closingBalance.subtract(netChange);

            BankStatement statement = BankStatement.builder()
                    .accountId(account.getId())
                    .customerId(account.getCustomerId())
                    .period(period)
                    .openingBalance(openingBalance)
                    .closingBalance(closingBalance)
                    .totalDebit(totalDebit)
                    .totalCredit(totalCredit)
                    .operationCount(ops.size())
                    .generatedAt(Instant.now())
                    .build();

            List<BankStatementLine> lines = ops.stream()
                    .map(op -> BankStatementLine.builder()
                            .statement(statement)
                            .operationDate(op.getOperationDate().toInstant(ZoneOffset.UTC))
                            .type(op.getType().name())
                            .amount(op.getAmount())
                            .description(op.getDescription())
                            .build())
                    .toList();
            statement.setLines(lines);

            return statement;
        };
    }

    /**
     * ItemWriter : garantit l'unicité (account_id, period).
     */
    @Bean
    public ItemWriter<BankStatement> statementWriter() {
        return chunk -> {
            for (BankStatement incoming : chunk) {
                if (statementRepository.findByAccountIdAndPeriod(incoming.getAccountId(), incoming.getPeriod()).isPresent()) {
                    log.info("Relevé déjà existant pour compte={} période={} -> ignoré (aucun doublon).",
                            incoming.getAccountId(), incoming.getPeriod());
                    continue;
                }
                statementRepository.save(incoming);
                log.info("Relevé généré : compte={} période={} ops={} ouverture={} clôture={}",
                        incoming.getAccountId(), incoming.getPeriod(), incoming.getOperationCount(),
                        incoming.getOpeningBalance(), incoming.getClosingBalance());
            }
        };
    }
}
