package com.order.system.scheduler;

import com.order.system.constants.OrderStatus;
import com.order.system.entities.Order;
import com.order.system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Component
public class OrderScheduler {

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
                System.out.println("Order " + order.getId() + " moved from PENDING to PROCESSING.");
            }
        }
    }
}
