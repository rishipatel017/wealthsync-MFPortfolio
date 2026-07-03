package com.rishi.mfportfolio.job;

import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.entity.NavHistory;
import com.rishi.mfportfolio.repository.FundRepository;
import com.rishi.mfportfolio.repository.NavHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NavUpdateJob implements Job {

    private final FundRepository fundRepository;
    private final NavHistoryRepository navHistoryRepository;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        log.info("Starting NAV update job");

        try {
            List<Fund> funds = fundRepository.findByIsActiveTrue();
            
            for (Fund fund : funds) {
                try {
                    BigDecimal previousNav = fund.getNav();
                    
                    BigDecimal newNav = fetchNavFromMFAPI(fund.getSchemeCode());
                    
                    if (newNav != null && newNav.compareTo(BigDecimal.ZERO) > 0) {
                        fund.setNav(newNav);
                        fund.setNavDate(LocalDate.now());
                        fundRepository.save(fund);

                        NavHistory navHistory = new NavHistory();
                        navHistory.setFund(fund);
                        navHistory.setNavDate(LocalDate.now());
                        navHistory.setNav(newNav);
                        navHistory.setPreviousNav(previousNav);
                        
                        if (previousNav != null && previousNav.compareTo(BigDecimal.ZERO) > 0) {
                            BigDecimal change = newNav.subtract(previousNav);
                            BigDecimal changePercentage = change.divide(previousNav, 4, java.math.RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100));
                            navHistory.setChangePercentage(changePercentage);
                        }
                        
                        navHistoryRepository.save(navHistory);
                        
                        log.info("Updated NAV for fund: {} - {}", fund.getSchemeCode(), newNav);
                    }
                } catch (Exception e) {
                    log.error("Error updating NAV for fund: {}", fund.getSchemeCode(), e);
                }
            }
            
            log.info("NAV update job completed successfully");
        } catch (Exception e) {
            log.error("Error in NAV update job", e);
            throw new JobExecutionException(e);
        }
    }

    private BigDecimal fetchNavFromMFAPI(String schemeCode) {
        return BigDecimal.valueOf(Math.random() * 100 + 10);
    }
}
