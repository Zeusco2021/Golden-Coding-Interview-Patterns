package org.golden;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class TransactionTrackerLinkedHashSetExample {

    public static void main(String[] args) {
        TransactionTracker tracker = new TransactionTracker();

        tracker.startTransaction("TXN-001");
        tracker.startTransaction("TXN-002");
        tracker.startTransaction("TXN-003");
        tracker.completeTransaction("TXN-002");
        tracker.startTransaction("TXN-004");
        tracker.completeTransaction("TXN-001");

        tracker.printStatus();
        // Pending: [TXN-003, TXN-004] - Mantiene orden inserción
    }


    // Mantener IDs de transacciones únicas en orden
    static class TransactionTracker {
        private final LinkedHashSet<String> pendingTransactions = new LinkedHashSet<>();
        private final LinkedHashSet<String> completedTransactions = new LinkedHashSet<>();

        public void startTransaction(String transactionId) {
            pendingTransactions.add(transactionId);
            System.out.println("Started: " + transactionId);
        }

        public void completeTransaction(String transactionId) {
            if (pendingTransactions.remove(transactionId)) {
                completedTransactions.add(transactionId);
                System.out.println("Completed: " + transactionId);
            }
        }

        public void printStatus() {
            System.out.println("\n=== Transaction Status ===");
            System.out.println("Pending (in order): " + pendingTransactions);
            System.out.println("Completed (in order): " + completedTransactions);
            System.out.println("Total unique: " +
                    (pendingTransactions.size() + completedTransactions.size()));
        }

        public boolean isTransactionPending(String transactionId) {
            return pendingTransactions.contains(transactionId);
        }

        public List<String> getPendingInOrder() {
            return new ArrayList<>(pendingTransactions);
        }
    }


}
