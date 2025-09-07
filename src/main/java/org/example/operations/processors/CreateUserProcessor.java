package org.example.operations.processors;

import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;
import org.example.user.User;
import org.example.user.UserService;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Scanner;

@Component
public class CreateUserProcessor implements OperationCommandProcessor {

    private final BufferedReader reader;
    private final UserService userService;

    public CreateUserProcessor(BufferedReader reader, UserService userService) {
        this.reader = reader;
        this.userService = userService;
    }

    @Override
    public void processOperation() {
        System.out.println("Enter login for new user:");
        String login = null;
        try {
            login = reader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
        User user = userService.createUser(login);
        System.out.println("User created: " + user.toString());
    }

    @Override
    public ConsoleOperationType getOperationType() {
        return ConsoleOperationType.USER_CREATE;
    }
}
