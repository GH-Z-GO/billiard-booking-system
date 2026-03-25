package com.billiard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Coach;
import com.billiard.mapper.CoachMapper;
import com.billiard.service.CoachService;
import org.springframework.stereotype.Service;

@Service
public class CoachServiceImpl extends ServiceImpl<CoachMapper, Coach> implements CoachService {
}
