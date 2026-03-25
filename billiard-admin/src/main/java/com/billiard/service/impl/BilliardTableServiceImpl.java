package com.billiard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.BilliardTable;
import com.billiard.mapper.BilliardTableMapper;
import com.billiard.service.BilliardTableService;
import org.springframework.stereotype.Service;

@Service
public class BilliardTableServiceImpl extends ServiceImpl<BilliardTableMapper, BilliardTable> implements BilliardTableService {
}
