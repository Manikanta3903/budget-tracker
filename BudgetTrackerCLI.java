import java.sql.*;
import java.util.Scanner;

public class BudgetTrackerCLI {
    private static final Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===========================");
            System.out.println("      Budget Tracker       ");
            System.out.println("===========================");
            System.out.println("1. Login");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            System.out.print("Choose an option (1-3): ");
            int choice = getValidatedInput(1, 3);

            switch (choice) {
                case 1 -> login();
                case 2 -> signUp();
                case 3 -> {
                    System.out.println("Exiting. Thank you!");
                    return;
                }
            }
        }
    }

    private static void login() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        if (DatabaseHelper.authenticateUser(username, password)) {
            currentUser = new User(username, password);
            System.out.println("Login successful!");
            showBudgetOptions();
        } else {
            System.out.println("Invalid credentials. Please try again.");
        }
    }

    private static void signUp() {
        System.out.print("Enter a new username: ");
        String username = scanner.nextLine();
        System.out.print("Enter a new password: ");
        String password = scanner.nextLine();
        if (DatabaseHelper.createUser(username, password)) {
            System.out.println("Signup successful! You can now log in.");
        } else {
            System.out.println("Signup failed. Username may already exist.");
        }
    }

    private static void showBudgetOptions() {
        while (true) {
            System.out.println("\n===========================");
            System.out.println("      Budget Options       ");
            System.out.println("===========================");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. Add Savings");
            System.out.println("4. View Expenses");
            System.out.println("5. View Savings");
            System.out.println("6. View Monthly Expenses");
            System.out.println("7. View Yearly Expenses");
            System.out.println("8. Logout");
            System.out.print("Choose an option (1-8): ");
            int choice = getValidatedInput(1, 8);

            switch (choice) {
                case 1 -> addIncome();
                case 2 -> addExpense();
                case 3 -> addSavings();
                case 4 -> viewExpenses();
                case 5 -> viewSavings();
                case 6 -> viewMonthlyExpenses();
                case 7 -> viewYearlyExpenses();
                case 8 -> {
                    currentUser = null;
                    System.out.println("Logged out successfully.");
                    return;
                }
            }
        }
    }

private static void addIncome() {
        System.out.print("Enter income description: ");
        String description = scanner.nextLine();
        System.out.print("Enter income amount: ");
        double amount = getValidatedDouble();

        System.out.print("Enter month (1-12): ");
        int month = getValidatedInput(1, 12);
        System.out.print("Enter year (e.g., 2025): ");
        int year = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        DatabaseHelper.addIncome(currentUser.getId(), description, amount, month, year);
        System.out.println("Income added: " + description + " - $" + amount + " for " + month + "/" + year);
    }

private static void addExpense() {
        System.out.print("Enter expense description: ");
        String description = scanner.nextLine();
        System.out.print("Enter expense amount: ");
        double amount = getValidatedDouble();
        System.out.print("Enter category (e.g., Food, Rent, Entertainment): ");
        String category = scanner.nextLine();

        System.out.print("Enter month (1-12): ");
        int month = getValidatedInput(1, 12);
        System.out.print("Enter year (e.g., 2025): ");
        int year = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        double totalIncome = DatabaseHelper.getTotalIncome(currentUser.getId());
        double totalExpenses = DatabaseHelper.getTotalExpenses(currentUser.getId(), month, year);
        double availableBalance = totalIncome - totalExpenses;

        if (amount > availableBalance) {
            System.out.println("\nError: Insufficient funds! You only have $" + availableBalance + " remaining in your savings.");
            return;
        }

        DatabaseHelper.addExpense(currentUser.getId(), description, amount, category, month, year);
        System.out.println("Expense added: " + description + " - $" + amount + " (" + category + ") for " + month + "/" + year);
    }
private static void addSavings() {
        System.out.print("Enter savings amount: ");
        double amount = getValidatedDouble();

        System.out.print("Enter month (1-12): ");
        int month = getValidatedInput(1, 12);
        System.out.print("Enter year (e.g., 2025): ");
        int year = scanner.nextInt();
        scanner.nextLine(); // Consume newline

        DatabaseHelper.addSavings(currentUser.getId(), amount, month, year);
    
    }
private static void viewExpenses() {
        System.out.println("\n--- Expense History ---");
        DatabaseHelper.getExpenses(currentUser.getId());
    }

    private static void viewSavings() {
        double totalSavings = DatabaseHelper.getTotalSavings(currentUser.getId());
        System.out.println("\n--- Total Savings ---");
        System.out.println("Total savings: $" + totalSavings);
    }
private static void viewMonthlyExpenses() {
        System.out.print("Enter the Month (1-12): ");
        int month = getValidatedInput(1, 12);
        System.out.print("Enter the Year (e.g., 2024): ");
        int year = scanner.nextInt();
        scanner.nextLine(); 
        DatabaseHelper.viewMonthlyExpenses(currentUser.getId(), month, year);
        generateSuggestions(currentUser.getId(), month, year);
    }

    private static void viewYearlyExpenses() {
        System.out.print("Enter the Year (e.g., 2024): ");
        int year = scanner.nextInt();
        scanner.nextLine(); 
        DatabaseHelper.viewYearlyExpenses(currentUser.getId(), year);
    }
    private static void generateSuggestions(int userId, int month, int year) {
        String sql = "SELECT category, SUM(amount) AS total FROM expenses WHERE user_id = ? AND month = ? AND year = ? GROUP BY category ORDER BY total DESC";
        try (Connection conn = DatabaseHelper.connect(); PreparedStatement pstmt = conn.prepareStatement(sql))
 {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, month);
            pstmt.setInt(3, year);
            ResultSet rs = pstmt.executeQuery();
            System.out.println("\n--- Suggestions to Improve Savings ---");
            while (rs.next()) {
                String category = rs.getString("category");
                double total = rs.getDouble("total");
                if (category != null) {
                    switch (category.toLowerCase()) {
                        case "smoking" -> {
                            if (total > 300) System.out.println("You're spending $" + total + " on smoking. Consider reducing or quitting to save more.");
                        }
                        case "entertainment" -> {
                            if (total > 2000) System.out.println("You're spending $" + total + " on entertainment. Try reducing this to increase savings.");
                        }
                        case "shopping" -> {
                            if (total > 5000) System.out.println("You're spending $" + total + " on shopping. Try reducing this to increase savings.");
                        }

                        default -> {
                            System.out.println("Consider categorizing expenses for better insights.");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error generating suggestions: " + e.getMessage());
        }
    }

    private static int getValidatedInput(int min, int max) {
        int input;
        while (true) {
            if (scanner.hasNextInt()) {
                input = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                if (input >= min && input <= max) {
                    break;
                } else {
                    System.out.print("Input out of range. Try again: ");
                }
            } else {
                System.out.print("Invalid input. Enter a number: ");
                scanner.next();
            }
        }
        return input;
    }

    private static double getValidatedDouble() {
        double value;
        while (true) {
            if (scanner.hasNextDouble()) {
                value = scanner.nextDouble();
                scanner.nextLine(); // Consume newline
                if (value > 0 && value < 1_000_000) {
                    break;
                } else {
                    System.out.print("Amount must be positive and less than $1,000,000. Try again: ");
                }
            } else {
                System.out.print("Invalid input. Enter a valid amount: ");
                scanner.next();
            }
        }
        return value;
    }

static class User {
    private final String username;

    public User(String username, String password) {
        this.username = username;
    }

    public int getId() {
        return DatabaseHelper.getUserId(username);
    }
}
class DatabaseHelper {
   private static final String URL = "jdbc:mysql://localhost:3306/budget_tracker?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "03092003";

    public static Connection connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }

public static boolean authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error authenticating user: " + e.getMessage());
            return false;
        }
    }
public static boolean createUser(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error creating user: " + e.getMessage());
            return false;
        }
    }
public static void addIncome(int userId, String description, double amount, int month, int year) {
    String sql = "INSERT INTO incomes (user_id, description, amount, month, year) VALUES (?, ?, ?, ?, ?)";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setString(2, description);
        pstmt.setDouble(3, amount);
        pstmt.setInt(4, month);
        pstmt.setInt(5, year);
        pstmt.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Error adding income: " + e.getMessage());
    }
}
public static double getTotalIncome(int userId) {
    String sql = "SELECT SUM(amount) AS total FROM incomes WHERE user_id = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("total");
        }
    } catch (SQLException e) {
        System.out.println("Error getting total income: " + e.getMessage());
    }
    return 0;
}
public static double getTotalExpenses(int userId, int month, int year) {
    double total = 0.0;
    String query = "SELECT SUM(amount) FROM expenses WHERE user_id = ? AND month = ? AND year = ?";
    
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(query)) {
        pstmt.setInt(1, userId);
        pstmt.setInt(2, month);
        pstmt.setInt(3, year);
        
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            total = rs.getDouble(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    return total;
}


public static void addExpense(int userId, String description, double amount, String category, int month, int year) {
    double totalIncome = getTotalIncome(userId, month, year);
    double totalExpenses = getTotalExpenses(userId, month, year);
    double previousSavings = getMonthlySavings(userId, month - 1, year); // Carry forward last month's savings

    double availableBalance = totalIncome + previousSavings - totalExpenses;

    if (amount > availableBalance) {
        System.out.println("Error: Insufficient funds! Available balance: $" + availableBalance);
        return;
    }

    // Deduct from savings only if income isn't enough
    double excess = (totalExpenses + amount) - totalIncome;

    if (excess > 0) { 
        if (excess <= previousSavings) {
            deductSavings(userId, excess, month - 1, year); // Deduct savings from previous month
        } else {
            System.out.println("Error: Not enough savings to cover this expense!");
            return;
        }
    }

    // Insert expense
    String sql = "INSERT INTO expenses (user_id, description, amount, category, month, year) VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setString(2, description);
        pstmt.setDouble(3, amount);
        pstmt.setString(4, category);
        pstmt.setInt(5, month);
        pstmt.setInt(6, year);
        pstmt.executeUpdate();
        System.out.println("Expense added: " + description + " - $" + amount + " (" + category + ") for " + month + "/" + year);
    } catch (SQLException e) {
        System.out.println("Error adding expense: " + e.getMessage());
    }
}




public static double getMonthlySavings(int userId, int month, int year) {
    if (month < 1) {
        month = 12;
        year -= 1;
    }
    String sql = "SELECT COALESCE(SUM(amount), 0) FROM savings WHERE user_id = ? AND month = ? AND year = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setInt(2, month);
        pstmt.setInt(3, year);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        System.out.println("Error fetching monthly savings: " + e.getMessage());
    }
    return 0;
}

public static void deductSavings(int userId, double amount, int month, int year) {
    String sql = "UPDATE savings SET amount = GREATEST(amount - ?, 0) WHERE user_id = ? AND month = ? AND year = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setDouble(1, amount);
        pstmt.setInt(2, userId);
        pstmt.setInt(3, month);
        pstmt.setInt(4, year);
        int rowsUpdated = pstmt.executeUpdate();
        if (rowsUpdated > 0) {
            System.out.println("Savings deducted: $" + amount);
        } else {
            System.out.println("No sufficient savings for deduction.");
        }
    } catch (SQLException e) {
        System.out.println("Error deducting savings: " + e.getMessage());
    }
}




public static void getExpenses(int userId) {
    String sql = "SELECT description, amount, category, month, year FROM expenses WHERE user_id = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            System.out.println("Description: " + rs.getString("description") + ", Amount: $" + rs.getDouble("amount")
                    + ", Category: " + rs.getString("category") + ", Date: " + rs.getInt("month") + "/" + rs.getInt("year"));
        }
    } catch (SQLException e) {
        System.out.println("Error retrieving expenses: " + e.getMessage());
    }
}


public static void addSavings(int userId, double amount, int month, int year) {
    double totalIncome = getTotalIncome(userId, month, year);
    double totalExpenses = getTotalExpenses(userId, month, year);
    double previousSavings = getMonthlySavings(userId, month - 1, year); // Get previous month's savings

    double availableBalance = totalIncome - totalExpenses;

    if (amount > availableBalance) {
        System.out.println("Error: You cannot save $" + amount + " due to insufficient balance.");
        return;
    }

    double newSavings = amount + previousSavings; // Add last month's savings

    String sql = "INSERT INTO savings (user_id, amount, month, year) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE amount = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setDouble(2, newSavings);
        pstmt.setInt(3, month);
        pstmt.setInt(4, year);
        pstmt.setDouble(5, newSavings);
        pstmt.executeUpdate();
        System.out.println("Savings updated successfully!");
    } catch (SQLException e) {
        System.out.println("Error updating savings: " + e.getMessage());
    }
}




public static double getTotalIncome(int userId, int month, int year) {
    String sql = "SELECT COALESCE(SUM(amount), 0) FROM incomes WHERE user_id = ? AND month = ? AND year = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setInt(2, month);
        pstmt.setInt(3, year);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble(1);
        }
    } catch (SQLException e) {
        System.out.println("Error fetching total income: " + e.getMessage());
    }
    return 0;
}


public static double getTotalSavings(int userId) {
    String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM savings WHERE user_id = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("total");
        }
    } catch (SQLException e) {
        System.out.println("Error getting total savings: " + e.getMessage());
    }
    return 0;
}
public static void viewMonthlyExpenses(int userId, int month, int year) {
    String sql = "SELECT description, amount, category FROM expenses WHERE user_id = ? AND month = ? AND year = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setInt(2, month);
        pstmt.setInt(3, year);
        ResultSet rs = pstmt.executeQuery();
        
        System.out.println("\n--- Monthly Expenses (" + month + "/" + year + ") ---");
        while (rs.next()) {
            System.out.println("Description: " + rs.getString("description") +
                               ", Amount: $" + rs.getDouble("amount") +
                               ", Category: " + rs.getString("category"));
        }
    } catch (SQLException e) {
        System.out.println("Error retrieving monthly expenses: " + e.getMessage());
    }
}

public static void viewYearlyExpenses(int userId, int year) {
    String sql = "SELECT description, amount, category, month FROM expenses WHERE user_id = ? AND year = ?";
    try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setInt(1, userId);
        pstmt.setInt(2, year);
        ResultSet rs = pstmt.executeQuery();
        
        System.out.println("\n--- Yearly Expenses (" + year + ") ---");
        while (rs.next()) {
            System.out.println("Month: " + rs.getInt("month") +
                               ", Description: " + rs.getString("description") +
                               ", Amount: $" + rs.getDouble("amount") +
                               ", Category: " + rs.getString("category"));
        }
    } catch (SQLException e) {
        System.out.println("Error retrieving yearly expenses: " + e.getMessage());
    }
}


public static int getUserId(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = connect(); PreparedStatement pstmt =
conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (SQLException e) {
            System.out.println("Error getting user ID: " + e.getMessage());
        }
        return 0;
    }  
} 
}   
