package com.flakehunter;

public class OrderService {

    public double calculateTotal(double price, int quantity) {
        if (price < 0 || quantity < 0) {
            throw new IllegalArgumentException("Invalid order details");
        }

        return price * quantity;
    }

    public boolean isEligibleForFreeDelivery(double total) {
        return total >= 500;
    }
}