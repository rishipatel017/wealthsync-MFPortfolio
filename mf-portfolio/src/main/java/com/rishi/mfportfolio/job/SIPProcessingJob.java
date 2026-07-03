package com.rishi.mfportfolio.job;

import com.rishi.mfportfolio.service.SIPService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SIPProcessingJob implements Job {

    private final SIPService sipService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting SIP processing job");

        try {
            sipService.processAllPendingSIPs();
            log.info("SIP processing job completed successfully");
        } catch (Exception e) {
            log.error("Error in SIP processing job", e);
            throw new JobExecutionException(e);
        }
    }
}
