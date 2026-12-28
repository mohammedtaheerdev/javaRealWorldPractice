package com.springboot.javaRealWorldPractice;

import java.util.HashMap;
import java.util.Map;

public class BankAccountService {

    private Map<String, Double> accounts = new HashMap<>();

    public BankAccountService() {
        // TODO
    }

    public void createAccount(String accountId, double initialBalance) {
        if(initialBalance < 0) {
            return;
        }
        if(!isValidAccountId(accountId)) {
            return;
        }
        accounts.putIfAbsent(accountId, initialBalance);
    }

    public void deposit(String accountId, double amount) {
        if(!Double.isFinite(amount) || amount <= 0) {
            return;
        }
        if(!accounts.containsKey(accountId)) {
            return;
        }
        accounts.put(accountId, accounts.get(accountId) + amount);
    }

    public boolean withdraw(String accountId, double amount) {
        if(!Double.isFinite(amount) || amount <= 0) {
            return false;
        }
        if(accounts.containsKey(accountId) == false) {
            return false;
        }
        Double existingAmount = accounts.get(accountId);
        if(existingAmount - amount < 0) {
            return false;
        }
        accounts.put(accountId, existingAmount - amount);
        return true;
    }

    public double getBalance(String accountId) {
        if(!accounts.containsKey(accountId)) {
            return 0;
        }
        return accounts.get(accountId);
    }

    public boolean transfer(String fromAccount, String toAccount, double amount) {
        if(!Double.isFinite(amount) || amount <= 0) {
            return false;
        }
        if(!accounts.containsKey(fromAccount)) {
            return false;
        }
        Double fromAmount = accounts.get(fromAccount);
        if(fromAmount - amount < 0) {
            return false;
        }
        if(!accounts.containsKey(toAccount)) {
            return false;
        }
        //If both exists
        accounts.put(fromAccount, fromAmount - amount);
        accounts.put(toAccount, accounts.get(toAccount) + amount);
        return true;
    }

    private boolean isValidAccountId(String accountId) {
        return accountId != null && !accountId.isBlank();
    }

    public static void main(String[] args) {

        BankAccountService service = new BankAccountService();

        service.createAccount("ACC101", 1000);
        service.createAccount("ACC102", 500);

        System.out.println(service.getBalance("ACC101")); // Expected: 1000

        service.deposit("ACC101", 500);
        System.out.println(service.getBalance("ACC101")); // Expected: 1500

        System.out.println(service.withdraw("ACC101", 300)); // Expected: true
        System.out.println(service.getBalance("ACC101")); // Expected: 1200

        System.out.println(service.withdraw("ACC101", 2000)); // Expected: false

        System.out.println(service.transfer("ACC101", "ACC102", 200)); // Expected: true

        System.out.println(service.getBalance("ACC101")); // Expected: 1000
        System.out.println(service.getBalance("ACC102")); // Expected: 700

        System.out.println(service.transfer("ACC101", "ACC999", 100)); // Expected: false
    }
}
