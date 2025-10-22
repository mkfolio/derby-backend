package iosolution.com.derby.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import iosolution.com.derby.service.user.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MyWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private JwtService jwtService;

    private static final Logger logger = LoggerFactory.getLogger(MyWebSocketHandler.class);
    private final List<WebSocketSession> sessions = new ArrayList<>();
    private final Map<Integer, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {

        String token = (String) session.getAttributes().get("token");
        List<String> roles = jwtService.extractClaim(token, claims -> claims.get("authorities", List.class));

        if(roles.contains("ADMIN") || roles.contains("TELLER")){
            sessions.add(session);
            logger.info("WebSocket connection established: {} with token {}", session.getId(), token);
        } else if (roles.contains("ROLE_MOBILE_USER")) {
            try{
                sessions.add(session);
                int mobileUserId = jwtService.extractClaim(token, claims -> claims.get("mobileUsersId", Integer.class));
                userSessions.put(mobileUserId, session);

                logger.info("WebSocket userSessions connection established: {} with token {}", userSessions, token);

            } catch (Exception e) {
                logger.error("Error processing token: {} no mobileUserId, this is an admin or teller", e.getMessage());
            }
        }else {
            logger.warn("No token provided for WebSocket connection: {}", session.getId());
            session.close();
        }
    }

    public void sendMessageToUser(int mobileUserId, String message) {
        WebSocketSession session = userSessions.get(mobileUserId);
        if (session != null && session.isOpen()) {
            try {
                session.sendMessage(new TextMessage(message));
                logger.info("Sent WebSocket message to mobileUserId {}: {}", mobileUserId, message);
            } catch (IOException e) {
                logger.error("Error sending WebSocket message to mobileUserId {}", mobileUserId, e);
            }
        } else {
            logger.warn("No open WebSocket session found for mobileUserId {}", mobileUserId);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        logger.info("Received WebSocket message: {}", message.getPayload());
        broadcastMessage(message);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        logger.info("WebSocket connection closed: {}", session.getId());
    }

    public void broadcastMessage(TextMessage message) {
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(message);
                    logger.info("Sent WebSocket message to session: {}", session.getId());
                } catch (IOException e) {
                    logger.error("Error sending WebSocket message", e);
                }
            }
        }
    }
}
