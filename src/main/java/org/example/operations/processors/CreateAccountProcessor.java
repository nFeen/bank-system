package org.example.operations.processors;

import org.example.account.AccountService;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.example.user.UserService;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Scanner;

@Component
public class CreateAccountProcessor implements OperationCommandProcessor {

    private final BufferedReader reader;
    private final UserService userService;
    private final AccountService accountService;

    public CreateAccountProcessor(BufferedReader reader, UserService userService, AccountService accountService) {
        this.reader = reader;
        this.userService = userService;
        this.accountService = accountService;
    }

    @Override
    public void processOperation() {
        try {
            System.out.println("Enter the user id:");
            int userId = Integer.parseInt(reader.readLine());
            var user = userService.findUserById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid user id: " + userId));
            var account = accountService.createAccount(user);
            user.getAccountList().add(account);
            System.out.println("Created account with id: %s for user: %s"
                    .formatted(account.getId(), user.getLogin()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CREATE;
    }
}
