package iosolution.com.derby.service.reporting;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketService  {

    private final SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    public WebSocketService(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    public void broadCastCloseModalTicket() {
        // Broadcasting to all clients subscribed to '/topic/fight-status'
        simpMessagingTemplate.convertAndSend("/topic/close-modal-ticket", "closeModalTicket");
    }

    public void declareStatusMonitor() {
        simpMessagingTemplate.convertAndSend("/topic/monitor-declaration", "MonitorUpdateBetStatus");
    }

    public void activateFightHistory() {
        simpMessagingTemplate.convertAndSend("/topic/monitor-declaration", "activateFightHistory");
    }

    public void changeBtnTransactionStatus() {
        simpMessagingTemplate.convertAndSend("/topic/btn-transaction-status-change", "btnTransactionStatusChange");
    }
}
