package com.lab.config;

import com.lab.service.EquipReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class SchedulingConfig {

    @Autowired
    private EquipReservationService reservationService;

    /**
     * 每5分钟检查一次超时未签到的预约，自动标记为违约
     */
    @Scheduled(fixedRate = 300000)
    public void processExpiredReservations() {
        reservationService.processExpiredReservations();
    }
}
