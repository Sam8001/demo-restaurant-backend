package com.example.demo_restaurant.service;

import com.example.demo_restaurant.dto.request.OrderRequest;
import com.example.demo_restaurant.dto.response.AdminOrderResponse;
import com.example.demo_restaurant.mapper.AdminOrderMapper;
import com.example.demo_restaurant.dto.response.OrderResponse;
import com.example.demo_restaurant.dto.response.OrderLiveStatus;
import org.springframework.context.ApplicationEventPublisher;
import com.example.demo_restaurant.exception.ConflictException;
import com.example.demo_restaurant.exception.ResourceNotFoundException;
import com.example.demo_restaurant.model.Order;
import com.example.demo_restaurant.model.OrderItem;
import com.example.demo_restaurant.model.enums.OrderStatus;
import com.example.demo_restaurant.model.enums.OrderType;
import com.example.demo_restaurant.model.enums.PaymentMethod;
import com.example.demo_restaurant.repository.CustomerRepository;
import com.example.demo_restaurant.repository.DishRepository;
import com.example.demo_restaurant.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderService {
    private static final Set<Integer> ACCEPTANCE_TIMES = Set.of(15, 30, 45, 90, 120);
    private final CustomerRepository customers;
    private final DishRepository dishes;
    private final OrderRepository orders;

    private final ApplicationEventPublisher events;

    public OrderService(CustomerRepository customers, DishRepository dishes, OrderRepository orders,
                        ApplicationEventPublisher events) {
        this.customers = customers;
        this.dishes = dishes;
        this.orders = orders;
        this.events = events;
    }

    @Transactional(readOnly = true)
    public List<AdminOrderResponse> getOrders() {
        return orders.findAllByOrderByIdDesc().stream().map(AdminOrderMapper::toResponse).toList();
    }

    @Transactional
    public AdminOrderResponse updateStatus(Long id, OrderStatus status) {
        var order = findForUpdate(id);
        if (order.getStatus() == OrderStatus.PENDING && status != OrderStatus.PENDING) {
            throw new ConflictException("Wähle zuerst eine Zeit, um die Bestellung anzunehmen.");
        }
        if (order.getStatus() != OrderStatus.PENDING && status == OrderStatus.PENDING) {
            throw new ConflictException("Eine angenommene Bestellung kann nicht erneut in die Warteschlange gestellt werden.");
        }
        order.setStatus(status);
        return publish(order, false);
    }

    @Transactional(readOnly = true)
    public OrderLiveStatus getLiveStatus(Long id, UUID token) {
        return orders.findByIdAndTrackingToken(id, token)
                .map(OrderLiveStatus::from)
                .orElseThrow(() -> new ResourceNotFoundException("Bestellung wurde nicht gefunden."));
    }

    @Transactional
    public AdminOrderResponse acceptOrder(Long id, Integer minutes) {
        if (minutes == null || !ACCEPTANCE_TIMES.contains(minutes)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wähle eine der verfügbaren Zeiten.");
        }
        var order = findForUpdate(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            if (minutes.equals(order.getEstimatedMinutes())) {
                return AdminOrderMapper.toResponse(order);
            }
            throw new ConflictException("Diese Bestellung wartet nicht mehr auf Annahme.");
        }
        order.accept(minutes);
        return publish(order, false);
    }

    private Order findForUpdate(Long id) {
        return orders.findForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bestellung wurde nicht gefunden."));
    }

    private AdminOrderResponse publish(Order order, boolean created) {
        var response = AdminOrderMapper.toResponse(order);
        events.publishEvent(new OrderChanged(response, OrderLiveStatus.from(order), created));
        return response;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        if (request.paymentMethod() != PaymentMethod.CASH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nur Barzahlung ist möglich.");
        }
        if (request.orderType() == OrderType.DELIVERY && request.address() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Eine Lieferadresse ist erforderlich.");
        }

        String phone = request.phone().replaceAll("[^+0-9]", "");
        if (!phone.matches("\\+?[0-9]{3,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Telefonnummer.");
        }
        var customer = customers.findByTelNo(phone).orElseGet(() -> {
            customers.insertIfAbsent(request.name().strip(), phone);
            return customers.findByTelNo(phone).orElseThrow();
        });
        var order = new Order(customer, BigDecimal.ZERO, PaymentMethod.CASH, request.orderType());
        if (request.email() != null && !request.email().isBlank()) {
            order.setContactEmail(request.email().strip());
        }
        if (request.notice() != null && !request.notice().isBlank()) {
            order.setNotice(request.notice().strip());
        }
        if (request.orderType() == OrderType.DELIVERY) {
            var address = request.address();
            order.setDeliveryStreet(address.street().strip());
            order.setDeliveryHouseNo(address.houseNo().strip());
            order.setDeliveryPostalCode(address.postalCode().strip());
            order.setDeliveryCity(address.city().strip());
        }

        BigDecimal total = BigDecimal.ZERO;
        for (var item : request.items()) {
            var dish = dishes.findById(item.dishId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ein Gericht wurde nicht gefunden."));
            if (!dish.isAvailable()) {
                throw new ConflictException(dish.getName() + " ist aktuell nicht verfügbar.");
            }
            var position = new OrderItem(order, dish, item.quantity(), item.notice());
            total = total.add(position.getUnitPrice().multiply(BigDecimal.valueOf(position.getQuantity())));
        }
        if (total.precision() - total.scale() > 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Der Bestellwert ist zu hoch.");
        }
        order.setTotalPrice(total);
        orders.save(order);
        publish(order, true);
        return new OrderResponse(order.getId(), order.getStatus(), order.getPaymentMethod(), total, order.getTrackingToken());
    }
}