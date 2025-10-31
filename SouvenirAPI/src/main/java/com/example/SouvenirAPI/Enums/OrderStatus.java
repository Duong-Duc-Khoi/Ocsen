package com.example.SouvenirAPI.Enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OrderStatus {
    PENDING, SHIPPING, COMPLETED, CANCELLED
}
