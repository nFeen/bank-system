package org.example.operations.processors;

import org.example.account.Account;
import org.example.account.AccountService;
import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.example.user.User;
import org.example.user.UserService;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;

@Component
public class CloseAccountProcessor implements OperationCommandProcessor {

    private final BufferedReader reader;
    private final AccountService accountService;
    private final UserService userService;

    public CloseAccountProcessor(BufferedReader reader,
                                 AccountService accountService,
                                 UserService userService
    ) {
        this.reader = reader;
        this.accountService = accountService;
        this.userService = userService;
    }

    @Override
    public void processOperation() {
        try {
            System.out.println("Enter account id to close:");
            int accountId = Integer.parseInt(reader.readLine());
            Account account = accountService.closeAccount(accountId);
            User user = userService.findUserById(account.getUserId())
                    .orElseThrow(() -> new  IllegalArgumentException("No such user with id: %d"
                            .formatted(account.getUserId())));
            user.getAccountList().remove(account);
            System.out.println("Account with id=%d closed".formatted(accountId));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.ACCOUNT_CLOSE;
    }
}
