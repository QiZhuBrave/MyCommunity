package com.community.service;

import com.community.entity.Transaction;
import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包服务接口
 */
public interface IWalletService {

    /**
     * 查询钱包余额
     */
    BigDecimal getBalance(Long userId);

    /**
     * 充值
     */
    void recharge(Long userId, BigDecimal amount);

    /**
     * 扣款
     */
    void deduct(Long userId, BigDecimal amount, Integer type, Long relatedId, String description);

    /**
     * 转账
     */
    void transfer(Long toUserId, BigDecimal amount, Long relatedId, String description);

    /**
     * 查询交易记录
     */
    List<Transaction> getTransactions(Long userId);

}
