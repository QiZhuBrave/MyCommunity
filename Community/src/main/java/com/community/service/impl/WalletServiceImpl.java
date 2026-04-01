package com.community.service.impl;

import com.community.common.BusinessException;
import com.community.common.ResultCode;
import com.community.entity.Transaction;
import com.community.entity.User;
import com.community.mapper.TransactionMapper;
import com.community.mapper.UserMapper;
import com.community.service.IWalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 钱包服务实现类
 */
@Service
public class WalletServiceImpl implements IWalletService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TransactionMapper transactionMapper;

    /**
     * 充值（虚拟）
     */
    @Override
    @Transactional
    public void recharge(Long userId, BigDecimal amount) {
        User user = userMapper.selectById(userId);
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        // 更新余额
        userMapper.updateBalance(userId, balanceAfter);

        // 记录交易
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setType(1); // 充值
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setDescription("虚拟钱包充值");
        transactionMapper.insert(transaction);
    }

    /**
     * 扣款
     */
    @Override
    @Transactional
    public void deduct(Long userId, BigDecimal amount, Integer type, Long relatedId, String description) {
        User user = userMapper.selectById(userId);
        BigDecimal balanceBefore = user.getBalance();

        // 检查余额
        if (balanceBefore.compareTo(amount) < 0) {
            throw new BusinessException(ResultCode.BALANCE_NOT_ENOUGH);
        }

        BigDecimal balanceAfter = balanceBefore.subtract(amount);

        // 更新余额
        userMapper.updateBalance(userId, balanceAfter);

        // 记录交易
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setType(type);
        transaction.setAmount(amount.negate()); // 负数表示扣款
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setRelatedId(relatedId);
        transaction.setDescription(description);
        transactionMapper.insert(transaction);
    }

    /**
     * 转账（订单收入）
     */
    @Override
    @Transactional
    public void transfer(Long userId, BigDecimal amount, Long relatedId, String description) {
        User user = userMapper.selectById(userId);
        BigDecimal balanceBefore = user.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(amount);

        // 更新余额
        userMapper.updateBalance(userId, balanceAfter);

        // 记录交易
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setType(3); // 订单收入
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setRelatedId(relatedId);
        transaction.setDescription(description);
        transactionMapper.insert(transaction);
    }

    /**
     * 查询交易记录
     */
    @Override
    public List<Transaction> getTransactions(Long userId) {
        return transactionMapper.selectByUserId(userId);
    }

    @Override
    public BigDecimal getBalance(Long userId) {
        User user = userMapper.selectById(userId);
        return user.getBalance();
    }

}