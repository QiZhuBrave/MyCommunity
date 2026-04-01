package com.community.mapper;

import com.community.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 交易记录Mapper接口
 */
@Mapper
public interface TransactionMapper {

    /**
     * 插入交易记录
     */
    int insert(Transaction transaction);

    /**
     * 查询用户的交易记录
     */
    List<Transaction> selectByUserId(@Param("userId") Long userId);

}