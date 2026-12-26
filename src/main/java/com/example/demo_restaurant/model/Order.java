package com.example.demo_restaurant.model;

import com.example.demo_restaurant.model.enums.OrderStatus;
import com.example.demo_restaurant.model.enums.OrderType;
import com.example.demo_restaurant.model.enums.PaymentMethod;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Column(name = "delivery_street", length = 150)
    private String deliveryStreet;

    @Column(name = "delivery_house_no", length = 10)
    private String deliveryHouseNo;

    @Column(name = "delivery_postal_code", length = 10)
    private String deliveryPostalCode;

    @Column(name = "delivery_city", length = 100)
    private String deliveryCity;

    @Column(length = 500)
    private String notice;

    public String getNotice() {
        return notice;
    }

    public void setNotice(String notice) {
        this.notice = notice;
    }

    @Column(name = "contact_email", length = 254)
    private String contactEmail;

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    @Column(name = "tracking_token", updatable = false)
    private UUID trackingToken;

    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    @Column(name = "expected_ready_at")
    private Instant expectedReadyAt;

    public UUID getTrackingToken() {
        return trackingToken;
    }

    public Integer getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public Instant getExpectedReadyAt() {
        return expectedReadyAt;
    }

    public void accept(int estimatedMinutes) {
        this.estimatedMinutes = estimatedMinutes;
        this.expectedReadyAt = Instant.now().plus(estimatedMinutes, ChronoUnit.MINUTES);
        this.status = OrderStatus.CONFIRMED;
    }

    protected Order() {
    }

    public Order(Customer customer, BigDecimal totalPrice, PaymentMethod paymentMethod, OrderType orderType) {
        this.trackingToken = UUID.randomUUID();
        this.customer = customer;
        this.totalPrice = totalPrice;
        this.paymentMethod = paymentMethod;
        this.orderType = orderType;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(OrderItem item) {
        Objects.requireNonNull(item, "item");
        if (item.getOrder() != null && item.getOrder() != this) {
            throw new IllegalArgumentException("The item already belongs to another order");
        }
        if (!items.contains(item)) {
            items.add(item);
            item.setOrder(this);
        }
    }

    public void removeItem(OrderItem item) {
        if (items.remove(item)) {
            item.setOrder(null);
        }
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    public String getDeliveryStreet() {
        return deliveryStreet;
    }

    public void setDeliveryStreet(String deliveryStreet) {
        this.deliveryStreet = deliveryStreet;
    }

    public String getDeliveryHouseNo() {
        return deliveryHouseNo;
    }

    public void setDeliveryHouseNo(String deliveryHouseNo) {
        this.deliveryHouseNo = deliveryHouseNo;
    }

    public String getDeliveryPostalCode() {
        return deliveryPostalCode;
    }

    public void setDeliveryPostalCode(String deliveryPostalCode) {
        this.deliveryPostalCode = deliveryPostalCode;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public void setDeliveryCity(String deliveryCity) {
        this.deliveryCity = deliveryCity;
    }
}
