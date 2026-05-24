package com.community.groupbuy.job;

import com.community.groupbuy.model.CommissionRecord;
import com.community.groupbuy.service.CommissionService;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CommissionSettlementJob {
    private final CommissionService commissionService;

    public CommissionSettlementJob(CommissionService commissionService) {
        this.commissionService = commissionService;
    }

    public List<CommissionRecord> settleCommissionRecords() {
        return commissionService.settleAllSettleable();
    }
}
