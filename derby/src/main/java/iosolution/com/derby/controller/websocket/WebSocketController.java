package iosolution.com.derby.controller.websocket;

import iosolution.com.derby.service.reporting.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebSocketController {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketController.class);

    @Autowired
    private WebSocketService webSocketService;

    @PostMapping("/close-modal-ticket")
    public void closeModalTicket() {
        logger.info("Request received to close modal ticket.");
        webSocketService.broadCastCloseModalTicket();
        logger.info("Modal ticket close message broadcasted.");
    }

    @PostMapping("/monitor-declaration")
    public void declareStatusMonitor() {
        logger.info("Request received to declare status monitor.");
        webSocketService.declareStatusMonitor();
        logger.info("Status monitor declaration broadcasted.");
    }

    @PostMapping("/monitor-activate-fight-history")
    public void activateFightHistory() {
        logger.info("Request received to activate fight history.");
        webSocketService.activateFightHistory();
        logger.info("Fight history activation message broadcasted.");
    }

    @PostMapping("/changeBtnTransactionStatus")
    public void changeBtnTransactionStatus() {
        logger.info("Request received to change btn transaction status.");
        webSocketService.changeBtnTransactionStatus();
        logger.info("Btn Transaction status change message broadcasted.");
    }

}
