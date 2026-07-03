package com.rishi.mfportfolio.service;

import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.entity.SIP;
import com.rishi.mfportfolio.entity.Transaction;
import com.rishi.mfportfolio.entity.User;
import com.rishi.mfportfolio.repository.FundRepository;
import com.rishi.mfportfolio.repository.SIPRepository;
import com.rishi.mfportfolio.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SIPService {

    private final SIPRepository sipRepository;
    private final UserRepository userRepository;
    private final FundRepository fundRepository;
    private final TransactionService transactionService;

    public List<SIP> getUserSIPs(Long userId) {
        return sipRepository.findByUserId(userId);
    }

    public List<SIP> getUserActiveSIPs(Long userId) {
        return sipRepository.findByUserIdAndStatus(userId, SIP.SIPStatus.ACTIVE);
    }

    public SIP getSIPById(Long id) {
        return sipRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SIP not found"));
    }

    @Transactional
    public SIP createSIP(Long userId, Long fundId, String name, BigDecimal amount, SIP.SIPFrequency frequency,
                         LocalDate startDate, LocalDate endDate, Integer sipDay, Boolean autoDebit, String notes) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Fund fund = fundRepository.findById(fundId)
                .orElseThrow(() -> new RuntimeException("Fund not found"));

        SIP sip = new SIP();
        sip.setUser(user);
        sip.setFund(fund);
        sip.setName(name);
        sip.setAmount(amount);
        sip.setFrequency(frequency);
        sip.setStartDate(startDate);
        sip.setEndDate(endDate);
        sip.setSipDay(sipDay);
        sip.setStatus(SIP.SIPStatus.ACTIVE);
        sip.setTotalInvested(BigDecimal.ZERO);
        sip.setTotalUnits(BigDecimal.ZERO);
        sip.setNextInstallmentDate(calculateNextInstallmentDate(startDate, frequency, sipDay));
        sip.setInstallmentsCompleted(0);
        sip.setAutoDebit(autoDebit);
        sip.setNotes(notes);

        return sipRepository.save(sip);
    }

    @Transactional
    public SIP updateSIP(Long id, SIP sipDetails) {
        SIP sip = getSIPById(id);

        sip.setName(sipDetails.getName());
        sip.setAmount(sipDetails.getAmount());
        sip.setFrequency(sipDetails.getFrequency());
        sip.setEndDate(sipDetails.getEndDate());
        sip.setSipDay(sipDetails.getSipDay());
        sip.setAutoDebit(sipDetails.getAutoDebit());
        sip.setNotes(sipDetails.getNotes());

        return sipRepository.save(sip);
    }

    @Transactional
    public SIP pauseSIP(Long id) {
        SIP sip = getSIPById(id);
        sip.setStatus(SIP.SIPStatus.PAUSED);
        return sipRepository.save(sip);
    }

    @Transactional
    public SIP resumeSIP(Long id) {
        SIP sip = getSIPById(id);
        sip.setStatus(SIP.SIPStatus.ACTIVE);
        sip.setNextInstallmentDate(calculateNextInstallmentDate(LocalDate.now(), sip.getFrequency(), sip.getSipDay()));
        return sipRepository.save(sip);
    }

    @Transactional
    public void cancelSIP(Long id) {
        SIP sip = getSIPById(id);
        sip.setStatus(SIP.SIPStatus.CANCELLED);
        sipRepository.save(sip);
    }

    @Transactional
    public void processSIPInstallment(Long sipId) {
        SIP sip = getSIPById(sipId);

        if (sip.getStatus() != SIP.SIPStatus.ACTIVE) {
            return;
        }

        if (sip.getEndDate() != null && LocalDate.now().isAfter(sip.getEndDate())) {
            sip.setStatus(SIP.SIPStatus.COMPLETED);
            sipRepository.save(sip);
            return;
        }

        Fund fund = sip.getFund();
        BigDecimal units = sip.getAmount().divide(fund.getNav(), 4, java.math.RoundingMode.HALF_DOWN);

        transactionService.createTransaction(
                sip.getUser().getId(),
                fund.getId(),
                Transaction.TransactionType.SIP_SWITCH,
                LocalDate.now(),
                units,
                fund.getNav(),
                "SIP Installment: " + sip.getName()
        );

        sip.setTotalInvested(sip.getTotalInvested().add(sip.getAmount()));
        sip.setTotalUnits(sip.getTotalUnits().add(units));
        sip.setInstallmentsCompleted(sip.getInstallmentsCompleted() + 1);
        sip.setNextInstallmentDate(calculateNextInstallmentDate(sip.getNextInstallmentDate(), sip.getFrequency(), sip.getSipDay()));

        sipRepository.save(sip);
    }

    @Transactional
    public void processAllPendingSIPs() {
        LocalDate today = LocalDate.now();
        List<SIP> pendingSIPs = sipRepository.findAllPendingSIPs(today);

        for (SIP sip : pendingSIPs) {
            try {
                processSIPInstallment(sip.getId());
            } catch (Exception e) {
                System.err.println("Error processing SIP " + sip.getId() + ": " + e.getMessage());
            }
        }
    }

    private LocalDate calculateNextInstallmentDate(LocalDate currentDate, SIP.SIPFrequency frequency, Integer sipDay) {
        if (sipDay == null) {
            sipDay = currentDate.getDayOfMonth();
        }

        return switch (frequency) {
            case DAILY -> currentDate.plusDays(1);
            case WEEKLY -> currentDate.plusWeeks(1);
            case MONTHLY -> {
                LocalDate nextMonth = currentDate.plusMonths(1);
                int maxDay = nextMonth.lengthOfMonth();
                int dayToUse = Math.min(sipDay, maxDay);
                yield nextMonth.withDayOfMonth(dayToUse);
            }
            case QUARTERLY -> {
                LocalDate nextQuarter = currentDate.plusMonths(3);
                int maxDay = nextQuarter.lengthOfMonth();
                int dayToUse = Math.min(sipDay, maxDay);
                yield nextQuarter.withDayOfMonth(dayToUse);
            }
        };
    }

    public Double getTotalActiveSIPAmount(Long userId) {
        return sipRepository.getTotalActiveSIPAmount(userId);
    }

    public Long countActiveSIPs(Long userId) {
        return sipRepository.countActiveSIPsByUserId(userId);
    }
}
