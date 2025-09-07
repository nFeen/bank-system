package org.example.account;

import org.example.user.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AccountService {

    private final Map<Integer, Account> accountMap;
    private int idCounter;
    private final AccountProperties accountProperties;

    public AccountService(AccountProperties accountProperties) {
        this.accountProperties = accountProperties;
        this.accountMap = new HashMap<>();
        this.idCounter = 0;
    }

    public Account createAccount(User user) {
        idCounter++;
        Account account = new Account(idCounter, user.getId(), accountProperties.getDefaultAccountAmount());
        accountMap.put(account.getId(), account);
        return account;
    }

    public Optional<Account> findAccountById(int id) {
        return Optional.ofNullable(accountMap.get(id));
    }

    public List<Account> getAllUserAccounts(int userId) {
        return accountMap.values()
                .stream()
                .filter(account -> account.getUserId() == userId)
                .toList();
    }

    public void depositAccount(int accountId, int moneyToDeposit) {
        var account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account with id %d does not exist".formatted(accountId)));
        if (moneyToDeposit <= 0) {
            throw new IllegalArgumentException("Money amount must be greater than 0: amount is %d".formatted(moneyToDeposit));
        }

        account.setMoneyAmount(account.getMoneyAmount() + moneyToDeposit);
    }

    public void withdrawFromAccount(int accountId, int amountToWithdraw) {
        var account = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account with id %d does not exist".formatted(accountId)));
        if (amountToWithdraw <= 0) {
            throw new IllegalArgumentException("Money amount must be greater than 0: amount is %d".formatted(amountToWithdraw));
        }
        if (account.getMoneyAmount() < amountToWithdraw) {
            throw new IllegalArgumentException("Amount to withdraw: %d is greater than account with id: %d has: %d"
                    .formatted(amountToWithdraw, accountId, account.getMoneyAmount()));
        }

        account.setMoneyAmount(account.getMoneyAmount() - amountToWithdraw);
    }

    public Account closeAccount(int accountId) {
        var accountToRemove = findAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account with id %d does not exist".formatted(accountId)));
        List<Account> accountList = getAllUserAccounts(accountToRemove.getUserId());
        if (accountList.size() == 1) {
            throw new IllegalArgumentException("Can't close the only one account");
        }
        Account accountToDeposit = accountList.stream()
                .filter(i -> i.getId() != accountId)
                .findFirst()
                .orElseThrow();
        accountToDeposit.setMoneyAmount(accountToDeposit.getMoneyAmount() + accountToRemove.getMoneyAmount());
        accountMap.remove(accountId);
        return accountToRemove;
    }

    public void transfer(int fromAccountId, int toAccountId, int amountToTransfer) {
        var fromAccount = findAccountById(fromAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Account with id %d does not exist".formatted(fromAccountId)));
        var toAccount = findAccountById(toAccountId)
                .orElseThrow(() -> new IllegalArgumentException("Account with id %d does not exist".formatted(toAccountId)));
        if (amountToTransfer <= 0) {
            throw new IllegalArgumentException("Money amount must be greater than 0: amount is %d".formatted(amountToTransfer));
        }
        if (fromAccount.getMoneyAmount() < amountToTransfer) {
            throw new IllegalArgumentException("Amount to transfer: %d is greater than account with id: %d has: %d"
                    .formatted(amountToTransfer, fromAccountId, fromAccount.getMoneyAmount()));
        }

        int totalAmountToDeposit = toAccount.getUserId() != fromAccount.getUserId()
                ? (int) (amountToTransfer - amountToTransfer * accountProperties.getTransferCommission())
                : amountToTransfer;
        fromAccount.setMoneyAmount(fromAccount.getMoneyAmount() - amountToTransfer);
        toAccount.setMoneyAmount(toAccount.getMoneyAmount() + totalAmountToDeposit);
    }
}
