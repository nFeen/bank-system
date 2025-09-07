package org.example.operations.processors;

import org.example.account.AccountService;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;

@Component
public class AccountTransferProcessor implements OperationCommandProcessor {

    private final BufferedReader reader;
    private final AccountService accountService;

    public AccountTransferProcessor(BufferedReader reader, AccountService accountService) {
        this.reader = reader;
        this.accountService = accountService;
    }

    @Override
    public void processOperation() {
        try {
            System.out.println("Enter source account ID:");
            int fromAccountId = Integer.parseInt(reader.readLine());
            System.out.println("Enter destination account ID:");
            int toAccountId = Integer.parseInt(reader.readLine());
            System.out.println("Enter amount of money to transfer:");
            int amountToTransfer = Integer.parseInt(reader.readLine());
            accountService.transfer(fromAccountId, toAccountId, amountToTransfer);
            System.out.println("Transfer successful. Source ID: %d. Destination ID: %d. Amount: %d"
                    .formatted(fromAccountId, toAccountId, amountToTransfer));
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_TRANSFER;
    }
}
