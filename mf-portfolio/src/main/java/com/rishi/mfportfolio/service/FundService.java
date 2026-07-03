package com.rishi.mfportfolio.service;

import com.rishi.mfportfolio.entity.Fund;
import com.rishi.mfportfolio.repository.FundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FundService {

    private final FundRepository fundRepository = null;

    @Cacheable(value = "funds", key = "#id")
    public Fund getFundById(Long id) {
        return fundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fund not found"));
    }

    @Cacheable(value = "funds", key = "#schemeCode")
    public Fund getFundBySchemeCode(String schemeCode) {
        return fundRepository.findBySchemeCode(schemeCode)
                .orElseThrow(() -> new RuntimeException("Fund not found"));
    }

    public Page<Fund> searchFunds(String keyword, Pageable pageable) {
        return fundRepository.searchFunds(keyword, pageable);
    }

    public Page<Fund> getFundsByCategory(String category, Pageable pageable) {
        return fundRepository.findByCategoryAndActive(category, pageable);
    }

    public Page<Fund> getFundsByRiskLevel(String riskLevel, Pageable pageable) {
        return fundRepository.findByRiskLevelAndActive(riskLevel, pageable);
    }

    public Page<Fund> getFundsByFundType(String fundType, Pageable pageable) {
        return fundRepository.findByFundTypeAndActive(fundType, pageable);
    }

    public List<Fund> getAllActiveFunds() {
        return fundRepository.findByIsActiveTrue();
    }

    @Transactional
    public Fund createFund(Fund fund) {
        return fundRepository.save(fund);
    }

    @Transactional
    public Fund updateFund(Long id, Fund fundDetails) {
        Fund fund = getFundById(id);
        fund.setName(fundDetails.getName());
        fund.setSchemeName(fundDetails.getSchemeName());
        fund.setCategory(fundDetails.getCategory());
        fund.setSubCategory(fundDetails.getSubCategory());
        fund.setAmc(fundDetails.getAmc());
        fund.setNav(fundDetails.getNav());
        fund.setNavDate(fundDetails.getNavDate());
        fund.setExpenseRatio(fundDetails.getExpenseRatio());
        fund.setExitLoad(fundDetails.getExitLoad());
        fund.setExitLoadDays(fundDetails.getExitLoadDays());
        fund.setMinInvestment(fundDetails.getMinInvestment());
        fund.setMinSip(fundDetails.getMinSip());
        fund.setSipFrequency(fundDetails.getSipFrequency());
        fund.setRiskLevel(fundDetails.getRiskLevel());
        fund.setFundType(fundDetails.getFundType());
        fund.setDescription(fundDetails.getDescription());
        fund.setLaunchDate(fundDetails.getLaunchDate());
        fund.setAum(fundDetails.getAum());
        fund.setReturns1y(fundDetails.getReturns1y());
        fund.setReturns3y(fundDetails.getReturns3y());
        fund.setReturns5y(fundDetails.getReturns5y());
        fund.setBenchmark(fundDetails.getBenchmark());
        return fundRepository.save(fund);
    }

    @Transactional
    public void deleteFund(Long id) {
        Fund fund = getFundById(id);
        fund.setIsDeleted(true);
        fundRepository.save(fund);
    }
}
