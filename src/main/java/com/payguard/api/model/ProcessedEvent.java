package com.payguard.api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "processed-events")
public class ProcessedEvent {
    @Id
    private String idempotencyKey; // stripe event id
    private LocalDateTime processedAt;
}
