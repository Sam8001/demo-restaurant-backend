package com.example.demo_restaurant.websocket;

import com.example.demo_restaurant.config.AdminAccessConfig;
import com.example.demo_restaurant.exception.ConflictException;
import com.example.demo_restaurant.exception.ResourceNotFoundException;
import com.example.demo_restaurant.service.OrderChanged;
import com.example.demo_restaurant.service.OrderService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderSocketHandler extends TextWebSocketHandler {
    private final OrderService orders;
    private final AdminAccessConfig access;
    private final JsonMapper json;
    private final Map<String, Subscription> subscriptions = new ConcurrentHashMap<>();

    public OrderSocketHandler(OrderService orders, AdminAccessConfig access, JsonMapper json) {
        this.orders = orders;
        this.access = access;
        this.json = json;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        session.setTextMessageSizeLimit(4096);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        Subscription subscription = subscriptions.get(session.getId());
        try {
            var command = json.readValue(message.getPayload(), Command.class);
            if (subscription == null) {
                subscribe(session, command);
            } else if (subscription.admin && "accept".equals(command.type()) && command.orderId() != null) {
                orders.acceptOrder(command.orderId(), command.minutes());
            } else if (subscription.admin && "refresh".equals(command.type())) {
                synchronized (subscription) {
                    subscription.send("snapshot", orders.getOrders());
                }
            } else {
                session.close(CloseStatus.POLICY_VIOLATION);
            }
        } catch (ResourceNotFoundException failure) {
            if (subscription == null) session.close(CloseStatus.POLICY_VIOLATION);
            else subscription.send("error", failure.getMessage());
        } catch (ConflictException failure) {
            if (subscription != null) subscription.send("error", failure.getMessage());
        } catch (ResponseStatusException failure) {
            if (subscription != null) subscription.send("error", failure.getReason());
        } catch (JacksonException | IllegalArgumentException failure) {
            session.close(CloseStatus.BAD_DATA);
        }
    }

    private void subscribe(WebSocketSession session, Command command) throws IOException {
        if ("admin".equals(command.type()) && access.isAuthorized(command.key())) {
            var subscription = new Subscription(session, true, null);
            synchronized (subscription) {
                subscriptions.put(session.getId(), subscription);
                subscription.send("snapshot", orders.getOrders());
            }
        } else if ("watch".equals(command.type()) && command.orderId() != null && command.token() != null) {
            var subscription = new Subscription(session, false, command.orderId());
            synchronized (subscription) {
                orders.getLiveStatus(command.orderId(), command.token());
                subscriptions.put(session.getId(), subscription);
                subscription.send("status", orders.getLiveStatus(command.orderId(), command.token()));
            }
        } else {
            session.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @TransactionalEventListener
    public void orderChanged(OrderChanged change) {
        for (var subscription : subscriptions.values()) {
            if (subscription.admin) {
                subscription.send(change.created() ? "new-order" : "order-updated", change.order());
            } else if (subscription.orderId.equals(change.status().id())) {
                subscription.send("status", change.status());
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        subscriptions.remove(session.getId());
    }

    private record Command(String type, String key, Long orderId, UUID token, Integer minutes) {}
    private record Event(String type, Object data) {}

    private final class Subscription {
        private final WebSocketSession session;
        private final boolean admin;
        private final Long orderId;

        private Subscription(WebSocketSession session, boolean admin, Long orderId) {
            this.session = session;
            this.admin = admin;
            this.orderId = orderId;
        }

        private synchronized void send(String type, Object data) {
            if (!session.isOpen()) return;
            try {
                session.sendMessage(new TextMessage(json.writeValueAsString(new Event(type, data))));
            } catch (IOException failure) {
                subscriptions.remove(session.getId());
                try {
                    session.close(CloseStatus.SERVER_ERROR);
                } catch (IOException ignored) {
                    // The connection is already unreachable.
                }
            }
        }
    }
}