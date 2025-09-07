package org.example.operations.processors;

import org.example.account.AccountService;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Scanner;

@Component
public class DepositAccountProcessor implements OperationCommandProcessor {

    private final BufferedReader reader;
    private final AccountService accountService;

    public DepositAccountProcessor(BufferedReader reader, AccountService accountService) {
        this.reader = reader;
        this.accountService = accountService;
    }

    @Override
    public void processOperation() {
        try {
            System.out.println("Enter account id:");
            int accountId = Integer.parseInt(reader.readLine());
            System.out.println("Enter amount to deposit:");
            int amountToDeposit = Integer.parseInt(reader.readLine());
            accountService.depositAccount(accountId, amountToDeposit);
            System.out.println("Successfully deposited amount %s to account with id %s"
                    .formatted(amountToDeposit, accountId));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_DEPOSIT;
    }
}
