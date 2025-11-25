package in.gogul.bank.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TransactionRequest {
    private String cardNumber;
    private String pin;
    private Long amount;
    private String type; // "withdraw" or "topup"



}
