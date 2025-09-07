package org.example;

import org.example.operations.ConsoleOperationType;
import org.example.operations.OperationCommandProcessor;

import java.io.BufferedReader;
import java.util.Map;

public class OperationConsoleListener {

    private final BufferedReader reader;
    private final Map<ConsoleOperationType, OperationCommandProcessor> processorMap;

    public OperationConsoleListener(BufferedReader reader, Map<ConsoleOperationType, OperationCommandProcessor> processorMap) {
        this.reader = reader;
        this.processorMap = processorMap;
    }

    public void listenUpdates() {
        while (!Thread.currentThread().isInterrupted()) {
            var operationType = listenNextOperation();
            if (operationType == null) {
                return;
            }
            processNextOperation(operationType);
        }
    }

    private ConsoleOperationType listenNextOperation() {
        System.out.println("Please type next operation: ");
        printAllAvailableOperations();
        try {
            while (!Thread.currentThread().isInterrupted()) {
                if (reader.ready()) {
                    var nextOperation = reader.readLine();
                    try {
                        return ConsoleOperationType.valueOf(nextOperation);
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid operation type, please try again.");
                    }
                }
            }
        } catch (Exception e) {
            if (!Thread.currentThread().isInterrupted()) {
                e.printStackTrace();
            }
        }
        return null;
    }

    private void printAllAvailableOperations() {
        processorMap.keySet().forEach(System.out::println);
    }

    private void processNextOperation(ConsoleOperationType operation) {
        try {
            var processor = processorMap.get(operation);
            processor.processOperation();
        } catch (Exception e) {
            System.out.printf("Error executing operation: %s. Error: %s\n", operation, e.getMessage());
        }
    }

    public void start() {
        System.out.println("Console listener started");
    }

    public void endListen() {
        System.out.println("Console listener finished listening");
    }
}
