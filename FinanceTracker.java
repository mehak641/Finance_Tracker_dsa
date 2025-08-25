import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Personal Finance Tracker with Budgeting and Sorting
 * All-in-one file implementation for guaranteed functionality
 */
public class FinanceTracker {
    // Scanner for user input
    private static final Scanner scanner = new Scanner(System.in);
    
    // Date formatter for display
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Current logged-in user
    private static String currentUser = null;
    
    // User budget
    private static double budget = 0;
    
    // Financial totals
    private static double totalIncome = 0;
    private static double totalExpenses = 0;
    
    // List to store all transactions
    private static List<Transaction> transactions = new ArrayList<>();
    
    // Queue to store recent transactions
    private static TransactionQueue recentTransactions = new TransactionQueue(5);
    
    // Map to store expenses by category
    private static Map<String, Double> expensesByCategory = new HashMap<>();
    
    // Directory for data storage
    private static final String DATA_DIR = "finance_data";
    
    /**
     * Main method - entry point of the application
     */
    public static void main(String[] args) {
        System.out.println("===== Personal Finance Tracker =====");
        
        // Create data directory
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
        
        // Main application loop
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }
    
    /**
     * Shows the login/register menu
     */
    private static void showLoginMenu() {
        System.out.println("\n1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
        String input = scanner.nextLine().trim();
        
        switch (input) {
            case "1":
                login();
                break;
            case "2":
                register();
                break;
            case "3":
                System.out.println("Thank you for using Personal Finance Tracker!");
                System.exit(0);
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }
    
    /**
     * Handles user login
     */
    private static void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        // Check if user exists and password matches
        File userFile = new File(DATA_DIR + File.separator + username + ".txt");
        if (!userFile.exists()) {
            System.out.println("User does not exist. Please register first.");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(userFile))) {
            String storedPassword = reader.readLine();
            if (!storedPassword.equals(password)) {
                System.out.println("Incorrect password. Please try again.");
                return;
            }
            
            // Login successful
            currentUser = username;
            System.out.println("Login successful. Welcome " + username + "!");
            
            // Load user data
            loadUserData();
        } catch (IOException e) {
            System.out.println("Error during login: " + e.getMessage());
        }
    }
    
    /**
     * Handles user registration
     */
    private static void register() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        
        if (username.isEmpty()) {
            System.out.println("Username cannot be empty.");
            return;
        }
        
        // Check if user already exists
        File userFile = new File(DATA_DIR + File.separator + username + ".txt");
        if (userFile.exists()) {
            System.out.println("Username already exists. Please choose a different one.");
            return;
        }
        
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }
        
        System.out.print("Initial budget: $");
        String budgetStr = scanner.nextLine().trim();
        double initialBudget = 0;
        
        try {
            initialBudget = Double.parseDouble(budgetStr);
            if (initialBudget < 0) {
                System.out.println("Budget cannot be negative. Setting to 0.");
                initialBudget = 0;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid budget amount. Setting to 0.");
        }
        
        // Create user file
        try (PrintWriter writer = new PrintWriter(new FileWriter(userFile))) {
            writer.println(password);
            
            // Create data file with initial budget
            File dataFile = new File(DATA_DIR + File.separator + username + "_data.txt");
            try (PrintWriter dataWriter = new PrintWriter(new FileWriter(dataFile))) {
                dataWriter.println("budget:" + initialBudget);
                dataWriter.println("income:0.0");
                dataWriter.println("expenses:0.0");
                dataWriter.println("transactions:");
            }
            
            System.out.println("Registration successful! You can now login.");
        } catch (IOException e) {
            System.out.println("Error during registration: " + e.getMessage());
        }
    }
    
    /**
     * Loads user data from file
     */
    private static void loadUserData() {
        transactions.clear();
        expensesByCategory.clear();
        recentTransactions = new TransactionQueue(5);
        budget = 0;
        totalIncome = 0;
        totalExpenses = 0;
        
        try (BufferedReader reader = new BufferedReader(
                new FileReader(DATA_DIR + File.separator + currentUser + "_data.txt"))) {
            
            String line;
            boolean transactionsSection = false;
            
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("budget:")) {
                    budget = Double.parseDouble(line.substring(7));
                } else if (line.startsWith("income:")) {
                    totalIncome = Double.parseDouble(line.substring(7));
                } else if (line.startsWith("expenses:")) {
                    totalExpenses = Double.parseDouble(line.substring(9));
                } else if (line.equals("transactions:")) {
                    transactionsSection = true;
                } else if (transactionsSection && !line.trim().isEmpty()) {
                    // Parse transaction line
                    // Format: type|amount|category|date|description
                    String[] parts = line.split("\\|");
                    if (parts.length >= 5) {
                        String type = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String category = parts[2];
                        Date date;
                        try {
                            date = dateFormat.parse(parts[3]);
                        } catch (ParseException e) {
                            date = new Date(); // Default to today if parse fails
                        }
                        String description = parts[4];
                        
                        // Create transaction
                        Transaction transaction = new Transaction(type, amount, category, date, description);
                        transactions.add(transaction);
                        
                        // Update category totals if expense
                        if (type.equalsIgnoreCase("expense")) {
                            double categoryTotal = expensesByCategory.getOrDefault(category.toLowerCase(), 0.0);
                            expensesByCategory.put(category.toLowerCase(), categoryTotal + amount);
                        }
                        
                        // Add to recent transactions
                        recentTransactions.enqueue(transaction);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading user data: " + e.getMessage());
        }
    }
    
    /**
     * Saves user data to file
     */
    private static void saveUserData() {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(DATA_DIR + File.separator + currentUser + "_data.txt"))) {
            
            writer.println("budget:" + budget);
            writer.println("income:" + totalIncome);
            writer.println("expenses:" + totalExpenses);
            writer.println("transactions:");
            
            for (Transaction transaction : transactions) {
                // Format: type|amount|category|date|description
                writer.println(
                    transaction.getType() + "|" + 
                    transaction.getAmount() + "|" + 
                    transaction.getCategory() + "|" + 
                    dateFormat.format(transaction.getDate()) + "|" + 
                    transaction.getDescription()
                );
            }
            
        } catch (IOException e) {
            System.out.println("Error saving user data: " + e.getMessage());
        }
    }
    
    /**
     * Shows the main menu for logged-in users
     */
    private static void showMainMenu() {
        System.out.println("\n===== Personal Finance Tracker =====");
        System.out.println("User: " + currentUser);
        System.out.println("Budget: $" + String.format("%.2f", budget));
        System.out.println("Total Income: $" + String.format("%.2f", totalIncome));
        System.out.println("Total Expenses: $" + String.format("%.2f", totalExpenses));
        System.out.println("Remaining Budget: $" + String.format("%.2f", budget - totalExpenses));
        
        if (totalExpenses > budget) {
            System.out.println("⚠️ WARNING: You have exceeded your budget!");
        }
        
        System.out.println("\n1. Add Transaction");
        System.out.println("2. View All Transactions");
        System.out.println("3. View Transactions by Type");
        System.out.println("4. View Transactions by Category");
        System.out.println("5. Sort Transactions");
        System.out.println("6. View Expense Categories");
        System.out.println("7. Update Budget");
        System.out.println("8. Delete Transaction");
        System.out.println("9. Logout");
        System.out.print("Choose an option: ");
        
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1":
                addTransaction();
                break;
            case "2":
                viewAllTransactions();
                break;
            case "3":
                viewTransactionsByType();
                break;
            case "4":
                viewTransactionsByCategory();
                break;
            case "5":
                sortTransactions();
                break;
            case "6":
                viewExpenseCategories();
                break;
            case "7":
                updateBudget();
                break;
            case "8":
                deleteTransaction();
                break;
            case "9":
                currentUser = null;
                transactions.clear();
                System.out.println("Logged out successfully.");
                break;
            default:
                System.out.println("Invalid option. Please try again.");
        }
    }
    
    /**
     * Handles adding a new transaction
     */
    private static void addTransaction() {
        System.out.println("\n==== Add Transaction ====");
        
        // Get transaction type
        String type = "";
        while (!type.equals("income") && !type.equals("expense")) {
            System.out.print("Type (income/expense): ");
            type = scanner.nextLine().toLowerCase().trim();
            if (!type.equals("income") && !type.equals("expense")) {
                System.out.println("Type must be 'income' or 'expense'.");
            }
        }
        
        // Get amount
        double amount = 0;
        boolean validAmount = false;
        while (!validAmount) {
            System.out.print("Amount: $");
            try {
                amount = Double.parseDouble(scanner.nextLine().trim());
                if (amount <= 0) {
                    System.out.println("Amount must be greater than zero.");
                } else {
                    validAmount = true;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
        
        // Get category
        String category = "";
        while (category.trim().isEmpty()) {
            System.out.print("Category (e.g., Food, Rent, Salary): ");
            category = scanner.nextLine().trim();
            if (category.trim().isEmpty()) {
                System.out.println("Category cannot be empty.");
            }
        }
        
        // Get date
        Date date = null;
        while (date == null) {
            System.out.print("Date (dd/MM/yyyy) or press Enter for today: ");
            String dateStr = scanner.nextLine().trim();
            
            if (dateStr.isEmpty()) {
                date = new Date(); // Today
            } else {
                try {
                    date = dateFormat.parse(dateStr);
                } catch (ParseException e) {
                    System.out.println("Invalid date format. Please use dd/MM/yyyy.");
                }
            }
        }
        
        // Get description
        System.out.print("Description: ");
        String description = scanner.nextLine().trim();
        
        // Create and add transaction
        Transaction transaction = new Transaction(type, amount, category, date, description);
        transactions.add(transaction);
        
        // Update totals
        if (type.equals("income")) {
            totalIncome += amount;
        } else {
            totalExpenses += amount;
            
            // Update category totals
            double categoryTotal = expensesByCategory.getOrDefault(category.toLowerCase(), 0.0);
            expensesByCategory.put(category.toLowerCase(), categoryTotal + amount);
        }
        
        // Add to recent transactions
        recentTransactions.enqueue(transaction);
        
        // Save data
        saveUserData();
        
        System.out.println("Transaction added successfully.");
        
        // Show warning if budget exceeded
        if (type.equals("expense") && totalExpenses > budget) {
            System.out.println("⚠️ WARNING: This expense has caused you to exceed your budget!");
        }
        
        // Wait for user to press Enter before returning to menu
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    /**
     * Displays all transactions
     */
    private static void viewAllTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            waitForEnter();
            return;
        }
        
        System.out.println("\n==== All Transactions ====");
        displayTransactions(transactions);
        waitForEnter();
    }
    
    /**
     * Displays transactions filtered by type
     */
    private static void viewTransactionsByType() {
        String type = "";
        while (!type.equals("income") && !type.equals("expense")) {
            System.out.print("Enter type (income/expense): ");
            type = scanner.nextLine().toLowerCase().trim();
            if (!type.equals("income") && !type.equals("expense")) {
                System.out.println("Type must be 'income' or 'expense'.");
            }
        }
        
        List<Transaction> filtered = new ArrayList<>();
        
        for (Transaction transaction : transactions) {
            if (transaction.getType().equalsIgnoreCase(type)) {
                filtered.add(transaction);
            }
        }
        
        if (filtered.isEmpty()) {
            System.out.println("No " + type + " transactions found.");
            waitForEnter();
            return;
        }
        
        System.out.println("\n==== " + type.toUpperCase() + " TRANSACTIONS ====");
        displayTransactions(filtered);
        waitForEnter();
    }
    
    /**
     * Displays transactions filtered by category
     */
    private static void viewTransactionsByCategory() {
        System.out.print("Enter category: ");
        String category = scanner.nextLine().trim();
        
        if (category.isEmpty()) {
            System.out.println("Category cannot be empty.");
            waitForEnter();
            return;
        }
        
        List<Transaction> filtered = new ArrayList<>();
        
        for (Transaction transaction : transactions) {
            if (transaction.getCategory().equalsIgnoreCase(category)) {
                filtered.add(transaction);
            }
        }
        
        if (filtered.isEmpty()) {
            System.out.println("No transactions found for category '" + category + "'.");
            waitForEnter();
            return;
        }
        
        System.out.println("\n==== TRANSACTIONS IN CATEGORY: " + category.toUpperCase() + " ====");
        displayTransactions(filtered);
        waitForEnter();
    }
    
    /**
     * Sorts and displays transactions
     */
    private static void sortTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to sort.");
            waitForEnter();
            return;
        }
        
        System.out.println("Sort by:");
        System.out.println("1. Amount (ascending)");
        System.out.println("2. Amount (descending)");
        System.out.println("3. Date (oldest first)");
        System.out.println("4. Date (newest first)");
        System.out.print("Choose an option: ");
        
        String input = scanner.nextLine().trim();
        List<Transaction> sorted = new ArrayList<>(transactions);
        
        switch (input) {
            case "1": // Amount ascending
                sorted.sort(Comparator.comparingDouble(Transaction::getAmount));
                System.out.println("\n==== TRANSACTIONS SORTED BY AMOUNT (ASCENDING) ====");
                break;
            case "2": // Amount descending
                sorted.sort((t1, t2) -> Double.compare(t2.getAmount(), t1.getAmount()));
                System.out.println("\n==== TRANSACTIONS SORTED BY AMOUNT (DESCENDING) ====");
                break;
            case "3": // Date oldest first
                sorted.sort(Comparator.comparing(Transaction::getDate));
                System.out.println("\n==== TRANSACTIONS SORTED BY DATE (OLDEST FIRST) ====");
                break;
            case "4": // Date newest first
                sorted.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));
                System.out.println("\n==== TRANSACTIONS SORTED BY DATE (NEWEST FIRST) ====");
                break;
            default:
                System.out.println("Invalid option.");
                waitForEnter();
                return;
        }
        
        displayTransactions(sorted);
        waitForEnter();
    }
    
    /**
     * Displays expense categories
     */
    private static void viewExpenseCategories() {
        if (expensesByCategory.isEmpty()) {
            System.out.println("No expense categories found.");
            waitForEnter();
            return;
        }
        
        System.out.println("\n==== EXPENSE CATEGORIES ====");
        System.out.println("-----------------------------");
        System.out.printf("%-20s %s\n", "CATEGORY", "AMOUNT");
        System.out.println("-----------------------------");
        
        // Sort categories by amount spent (highest first)
        List<Map.Entry<String, Double>> sortedCategories = new ArrayList<>(expensesByCategory.entrySet());
        sortedCategories.sort((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()));
        
        for (Map.Entry<String, Double> entry : sortedCategories) {
            System.out.printf("%-20s $%.2f\n", 
                    entry.getKey().toUpperCase(), 
                    entry.getValue());
        }
        System.out.println("-----------------------------");
        System.out.println("Total Expenses: $" + String.format("%.2f", totalExpenses));
        
        waitForEnter();
    }
    
    /**
     * Updates the budget
     */
    private static void updateBudget() {
        System.out.println("Current budget: $" + String.format("%.2f", budget));
        System.out.print("Enter new budget: $");
        
        try {
            double newBudget = Double.parseDouble(scanner.nextLine().trim());
            if (newBudget < 0) {
                System.out.println("Budget cannot be negative.");
                waitForEnter();
                return;
            }
            
            budget = newBudget;
            saveUserData();
            
            System.out.println("Budget updated successfully to $" + String.format("%.2f", budget));
            
            if (totalExpenses > budget) {
                System.out.println("Warning: Your expenses exceed your new budget!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount. Please enter a valid number.");
        }
        
        waitForEnter();
    }
    
    /**
     * Deletes a transaction
     */
    private static void deleteTransaction() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions to delete.");
            waitForEnter();
            return;
        }
        
        System.out.println("\n==== SELECT TRANSACTION TO DELETE ====");
        
        // Display transactions with numbers
        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            System.out.printf("%d. [%s] $%.2f - %s - %s - %s\n", 
                    i + 1, 
                    t.getType().toUpperCase(), 
                    t.getAmount(), 
                    t.getCategory(), 
                    dateFormat.format(t.getDate()), 
                    t.getDescription());
        }
        
        System.out.print("\nEnter transaction number to delete (0 to cancel): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            
            if (choice == 0) {
                return;
            }
            
            if (choice < 1 || choice > transactions.size()) {
                System.out.println("Invalid transaction number.");
                waitForEnter();
                return;
            }
            
            // Get the transaction to delete
            int index = choice - 1;
            Transaction transaction = transactions.get(index);
            
            // Update totals
            if (transaction.getType().equalsIgnoreCase("income")) {
                totalIncome -= transaction.getAmount();
            } else if (transaction.getType().equalsIgnoreCase("expense")) {
                totalExpenses -= transaction.getAmount();
                
                // Update category totals
                String category = transaction.getCategory().toLowerCase();
                double categoryTotal = expensesByCategory.get(category);
                expensesByCategory.put(category, categoryTotal - transaction.getAmount());
                
                // Remove category if total is zero or negative
                if (expensesByCategory.get(category) <= 0) {
                    expensesByCategory.remove(category);
                }
            }
            
            // Remove the transaction
            transactions.remove(index);
            
            // Rebuild recent transactions
            recentTransactions = new TransactionQueue(5);
            
            // Get 5 most recent transactions for the queue
            List<Transaction> sorted = new ArrayList<>(transactions);
            sorted.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));
            
            int count = 0;
            for (Transaction t : sorted) {
                if (count >= 5) break;
                recentTransactions.enqueue(t);
                count++;
            }
            
            saveUserData();
            
            System.out.println("Transaction deleted successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
        
        waitForEnter();
    }
    
    /**
     * Displays a list of transactions
     */
    private static void displayTransactions(List<Transaction> transactionList) {
        System.out.println("--------------------------------------------------------------------");
        System.out.printf("%-10s %-10s %-15s %-12s %-20s\n", 
                "TYPE", "AMOUNT", "CATEGORY", "DATE", "DESCRIPTION");
        System.out.println("--------------------------------------------------------------------");
        
        for (Transaction t : transactionList) {
            System.out.printf("%-10s $%-9.2f %-15s %-12s %-20s\n", 
                    t.getType().toUpperCase(),
                    t.getAmount(),
                    t.getCategory(),
                    dateFormat.format(t.getDate()),
                    t.getDescription());
        }
        System.out.println("--------------------------------------------------------------------");
        System.out.println("Total: " + transactionList.size() + " transaction(s)");
    }
    
    /**
     * Waits for the user to press Enter
     */
    private static void waitForEnter() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    /**
     * Transaction class - represents a financial transaction
     */
    private static class Transaction {
        private final String id;
        private final String type;
        private final double amount;
        private final String category;
        private final Date date;
        private final String description;
        
        /**
         * Constructor
         */
        public Transaction(String type, double amount, String category, Date date, String description) {
            this.id = generateId();
            this.type = type;
            this.amount = amount;
            this.category = category;
            this.date = date;
            this.description = description;
        }
        
        // Getters
        public String getId() { return id; }
        public String getType() { return type; }
        public double getAmount() { return amount; }
        public String getCategory() { return category; }
        public Date getDate() { return date; }
        public String getDescription() { return description; }
        
        /**
         * Generates a unique ID for the transaction
         */
        private String generateId() {
            return UUID.randomUUID().toString();
        }
    }
    
    /**
     * TransactionQueue class - implements a queue data structure for transactions
     */
    private static class TransactionQueue {
        private final int capacity;
        private final LinkedList<Transaction> queue;
        
        /**
         * Constructor
         */
        public TransactionQueue(int capacity) {
            this.capacity = capacity;
            this.queue = new LinkedList<>();
        }
        
        /**
         * Adds a transaction to the queue
         */
        public void enqueue(Transaction transaction) {
            if (queue.size() >= capacity) {
                queue.removeFirst(); // Remove oldest transaction if at capacity
            }
            queue.addLast(transaction);
        }
        
        /**
         * Removes and returns the oldest transaction
         */
        public Transaction dequeue() {
            return queue.isEmpty() ? null : queue.removeFirst();
        }
        
        /**
         * Checks if the queue is empty
         */
        public boolean isEmpty() {
            return queue.isEmpty();
        }
        
        /**
         * Returns the size of the queue
         */
        public int size() {
            return queue.size();
        }
        
        /**
         * Clears the queue
         */
        public void clear() {
            queue.clear();
        }
    }
}