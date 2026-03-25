package com.billiard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Notice;
import com.billiard.mapper.NoticeMapper;
import com.billiard.service.NoticeService;
import org.springframework.stereotype.Service;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {
}
