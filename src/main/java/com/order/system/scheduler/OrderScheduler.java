package com.order.system.scheduler;

import com.order.system.constants.OrderStatus;
import com.order.system.entities.Order;
import com.order.system.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
public class OrderScheduler {

    private static final Logger log = LoggerFactory.getLogger(OrderScheduler.class);
    @Autowired
    private OrderService orderService;

    // Runs every 5 minutes (300000 milliseconds)
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void processPendingOrders() {
        List<Order> pendingOrders = orderService.findPendingOrders();
        for (Order order : pendingOrders) {
            if (order.getStatus() == OrderStatus.PENDING) {
                orderService.updateOrderStatus(order.getId(), OrderStatus.PROCESSING);
                log.info("Order - {} moved from PENDING to PROCESSING.", order.getId());
            }
        }
    }
}
