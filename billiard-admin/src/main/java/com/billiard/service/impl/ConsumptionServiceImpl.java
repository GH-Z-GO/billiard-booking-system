package com.billiard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Consumption;
import com.billiard.mapper.ConsumptionMapper;
import com.billiard.service.ConsumptionService;
import org.springframework.stereotype.Service;

@Service
public class ConsumptionServiceImpl extends ServiceImpl<ConsumptionMapper, Consumption> implements ConsumptionService {
}
