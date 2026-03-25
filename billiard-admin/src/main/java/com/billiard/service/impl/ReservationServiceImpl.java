package com.billiard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.billiard.entity.Reservation;
import com.billiard.mapper.ReservationMapper;
import com.billiard.service.ReservationService;
import org.springframework.stereotype.Service;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {
}
