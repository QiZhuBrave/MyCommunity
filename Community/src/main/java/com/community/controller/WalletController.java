package com.community.controller;

import com.community.common.Result;
import com.community.dto.RechargeRequest;
import com.community.entity.Transaction;
import com.community.service.IWalletService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 钱包控制器 - RESTful风格
 */
@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    @Autowired
    private IWalletService walletService;

    /**
     * 充值（虚拟）
     * POST /api/wallets/me/recharge
     */
    @PostMapping("/me/recharge")
    public Result<?> recharge(HttpServletRequest request,
                             @RequestBody RechargeRequest rechargeRequest) {
        Long userId = (Long) request.getAttribute("userId");
        walletService.recharge(userId, rechargeRequest.getAmount());
        return Result.success("充值成功");
    }

    /**
     * 查询交易记录
     * GET /api/wallets/me/transactions
     */
    @GetMapping("/me/transactions")
    public Result<List<Transaction>> getTransactions(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Transaction> transactions = walletService.getTransactions(userId);
        return Result.success(transactions);
    }

}
