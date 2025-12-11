package com.crypto_flip.wallet.service.impl;

import com.bayfi.wallet.enums.DisbursementStatus;
import com.bayfi.wallet.repositories.DisbursementRepository;
import com.bayfi.wallet.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DisbursementReconciliationJob {
    private static final Logger log = LoggerFactory.getLogger(DisbursementReconciliationJob.class);
    private final DisbursementRepository disbursementRepository;
    private final PaymentService paymentService;

    public DisbursementReconciliationJob(DisbursementRepository disbursementRepository, PaymentService paymentService) {
        this.disbursementRepository = disbursementRepository;
        this.paymentService = paymentService;
    }

    /**
     * Runs every 2 minutes (120_000 ms) by default.
     * You can externalize the rate in application.yml
     */
    @Scheduled(fixedDelayString = "${wallet.disbursement.reconcile-delay-ms:120000}")
    public void reconcilePending() {
        // fetch up to 200 oldest pending/processing transactions
        var pending = disbursementRepository.findTop200ByStatusInOrderByCreatedAtAsc(
                List.of(DisbursementStatus.PENDING, DisbursementStatus.PROCESSING)
        );

        if (pending.isEmpty()) {
            return;
        }

        log.info("DisbursementReconciliationJob: found {} items to reconcile", pending.size());

        pending.forEach(d -> {
            try {
                // delegate to service – service will call provider and finalize
               // paymentService.reconcileDisbursementByReference(d.getReference());
            } catch (Exception e) {
                // we don't want the whole job to crash because of one
                log.warn("Reconciliation failed for {}: {}", d.getReference(), e.getMessage());
            }
        });
    }
}
