package com.community.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.community.groupbuy.model.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
