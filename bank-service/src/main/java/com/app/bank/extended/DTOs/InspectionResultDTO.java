package com.app.bank.extended.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InspectionResultDTO {
    private String transactionReference;

    private boolean blocked;

    private String fraudColor;

    private int fraudScore;

    private String reason;
}
