package dishy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;
import dishy.UserService;
import dishy.OrderService;

interface FoodOrderSystem {
    void initializeSystem();
    void showMainInterface();
}

abstract class MenuManager {
    protected FoodItem[] vegItems;
    protected FoodItem[] nonVegItems;
    protected FoodItem[] festivalItems;

    public abstract void loadMenu();
    public FoodItem[] getVegItems() { return vegItems; }
    public FoodItem[] getNonVegItems() { return nonVegItems; }
    public FoodItem[] getFestivalItems() { return festivalItems; }
}

class SouthIndianMenuManager extends MenuManager {
    public SouthIndianMenuManager() {
        loadMenu();
    }

    @Override
    public void loadMenu() {
        this.vegItems = new FoodItem[]{
                new FoodItem("Idli", 50, true), new FoodItem("Dosa", 70, true),
                new FoodItem("Pongal", 80, true), new FoodItem("Sambar Rice", 90, true),
                new FoodItem("Lemon Rice", 60, true), new FoodItem("Curd Rice", 55, true),
                new FoodItem("Medu Vada", 65, true)
        };

        this.nonVegItems = new FoodItem[]{
                new FoodItem("Chicken Biryani", 180, false), new FoodItem("Mutton Biryani", 250, false),
                new FoodItem("Fish Curry", 150, false), new FoodItem("Prawn Masala", 220, false),
                new FoodItem("Chicken Chettinad", 200, false), new FoodItem("Egg Curry", 120, false)
        };

        this.festivalItems = new FoodItem[]{
                new FoodItem("Pongal Festival Platter", 300, true), new FoodItem("Diwali Sweet Box", 250, true),
                new FoodItem("Christmas Special Meal", 350, false), new FoodItem("Easter Special", 280, true),
                new FoodItem("New Year Feast", 400, false), new FoodItem("Festival Biryani", 320, false)
        };
    }
}

class FoodItem {
    private String name;
    private int price;
    private boolean isVeg;

    public FoodItem(String name, int price, boolean isVeg) {
        this.name = name;
        this.price = price;
        this.isVeg = isVeg;
    }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public boolean isVeg() { return isVeg; }
    public String getDisplayName() {
        return (isVeg ? "🍃 " : "🍗 ") + name + " - ₹" + price;
    }
}

class CartItem {
    private FoodItem foodItem;
    private int quantity;
    public CartItem(FoodItem foodItem, int quantity) {
        this.foodItem = foodItem;
        this.quantity = quantity;
    }
    public int getTotalPrice() { return foodItem.getPrice() * quantity; }
    public String getItemName() { return foodItem.getName(); }
    public int getQuantity() { return quantity; }
    public int getUnitPrice() { return foodItem.getPrice(); }
}

public class Dishly implements FoodOrderSystem {
    private JFrame mainFrame;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private String loggedInUser;
    private List<CartItem> cart;
    private UserService userService;
    private OrderService orderService;
    private MenuManager menuManager;
    private JTextArea miniCartArea;
    private JLabel miniCartTotal;

    public Dishly() {
        userService = new UserDAO();
        orderService = new OrderDAO();
        cart = new ArrayList<>();
        menuManager = new SouthIndianMenuManager();
        initializeSystem();
    }

    @Override
    public void initializeSystem() { initializeGUI(); }
    @Override
    public void showMainInterface() { showLoginScreen(); }

    private void initializeGUI() {
        mainFrame = new JFrame("Dishly - Food Delivery");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(700, 600);
        mainFrame.setLocationRelativeTo(null);
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainFrame.add(mainPanel);
        showMainInterface();
        mainFrame.setVisible(true);
    }

    private void showLoginScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField userField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");
        JButton signupBtn = new JButton("Signup");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; panel.add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; panel.add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginBtn); buttonPanel.add(signupBtn);
        panel.add(buttonPanel, gbc);

        loginBtn.addActionListener(e -> handleLogin(userField.getText(), new String(passField.getPassword())));
        signupBtn.addActionListener(e -> handleSignup(userField.getText(), new String(passField.getPassword())));

        mainPanel.add(panel, "Login");
        cardLayout.show(mainPanel, "Login");
    }

    private void handleLogin(String user, String pass) {
        try {
            if (userService.login(user, pass)) {
                loggedInUser = user; cart.clear(); showMainMenu();
            } else showMessage("Login Failed", "Invalid credentials");
        } catch (SQLException e) { showMessage("Error", "Database error: " + e.getMessage()); }
    }

    private void handleSignup(String user, String pass) {
        try {
            if (userService.signup(user, pass)) showMessage("Success", "Signup successful! Please login.");
        } catch (SQLException e) { showMessage("Error", e.getMessage()); }
    }

    private void showMainMenu() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        String[] buttons = {"Order Food", "View Cart", "Checkout", "View Orders", "Logout"};
        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.addActionListener(new MainMenuListener());
            panel.add(btn);
        }
        mainPanel.add(panel, "MainMenu");
        cardLayout.show(mainPanel, "MainMenu");
    }

    class MainMenuListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case "Order Food": showOrderMenu(); break;
                case "View Cart": showCart(); break;
                case "Checkout": checkout(); break;
                case "View Orders": viewOrders(); break;
                case "Logout": logout(); break;
            }
        }
    }

    private void showOrderMenu() {
        JPanel panel = new JPanel(new BorderLayout());
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🍃 Vegetarian", createCategoryPanel("🍃 VEGETARIAN", menuManager.getVegItems()));
        tabbedPane.addTab("🍗 Non-Veg", createCategoryPanel("🍗 NON-VEGETARIAN", menuManager.getNonVegItems()));
        tabbedPane.addTab("🎉 Festival Special", createCategoryPanel("🎉 FESTIVAL SPECIAL", menuManager.getFestivalItems()));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(tabbedPane, BorderLayout.CENTER);
        JButton backBtn = new JButton("Back to Menu");
        backBtn.addActionListener(e -> showMainMenu());
        JPanel buttonPanel = new JPanel(); buttonPanel.add(backBtn);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("🛒 Your Cart"));
        rightPanel.setPreferredSize(new Dimension(220, 0));
        miniCartArea = new JTextArea(12, 20); miniCartArea.setEditable(false); miniCartArea.setFont(new Font("Arial", Font.PLAIN, 12));
        miniCartTotal = new JLabel("Total: ₹0"); miniCartTotal.setFont(new Font("Arial", Font.BOLD, 14));
        JButton viewCartBtn = new JButton("View Full Cart"); viewCartBtn.addActionListener(e -> showCart());
        rightPanel.add(new JScrollPane(miniCartArea), BorderLayout.CENTER);
        rightPanel.add(miniCartTotal, BorderLayout.NORTH); rightPanel.add(viewCartBtn, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(450); panel.add(splitPane, BorderLayout.CENTER);
        updateMiniCart(); mainPanel.add(panel, "OrderMenu"); cardLayout.show(mainPanel, "OrderMenu");
    }

    private JPanel createCategoryPanel(String title, FoodItem[] items) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16)); titleLabel.setForeground(Color.BLUE);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel itemsPanel = new JPanel(new GridLayout(items.length, 1, 5, 5));
        JCheckBox[] checkboxes = new JCheckBox[items.length];
        JSpinner[] spinners = new JSpinner[items.length];

        for (int i = 0; i < items.length; i++) {
            JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            final int index = i;
            checkboxes[i] = new JCheckBox(items[i].getDisplayName());
            spinners[i] = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1)); spinners[i].setEnabled(false);
            checkboxes[i].addActionListener(e -> spinners[index].setEnabled(checkboxes[index].isSelected()));
            itemPanel.add(checkboxes[i]); itemPanel.add(new JLabel("Qty:")); itemPanel.add(spinners[i]);
            itemsPanel.add(itemPanel);
        }

        JButton addBtn = new JButton("Add Selected to Cart");
        addBtn.addActionListener(e -> {
            for (int i = 0; i < items.length; i++) {
                if (checkboxes[i].isSelected()) {
                    int qty = (Integer) spinners[i].getValue();
                    if (qty > 0) {
                        cart.add(new CartItem(items[i], qty));
                        checkboxes[i].setSelected(false); spinners[i].setValue(0); spinners[i].setEnabled(false);
                    }
                }
            }
            updateMiniCart(); showMessage("Success", "Items added to cart!");
        });

        panel.add(new JScrollPane(itemsPanel), BorderLayout.CENTER);
        panel.add(addBtn, BorderLayout.SOUTH); return panel;
    }

    private void updateMiniCart() {
        if (miniCartArea == null) return;
        StringBuilder cartText = new StringBuilder(); int total = 0;
        for (CartItem item : cart) {
            cartText.append("• ").append(item.getItemName()).append(" x").append(item.getQuantity())
                    .append(" - ₹").append(item.getTotalPrice()).append("\n");
            total += item.getTotalPrice();
        }
        if (cart.isEmpty()) cartText.append("Cart is empty\nAdd items from menu!");
        miniCartArea.setText(cartText.toString()); miniCartTotal.setText("Total: ₹" + total);
    }

    private void showCart() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Item", "Price", "Qty", "Total"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model); int total = 0;
        for (CartItem item : cart) {
            int unitPrice = item.getUnitPrice(); int quantity = item.getQuantity();
            int itemTotal = item.getTotalPrice(); total += itemTotal;
            model.addRow(new Object[]{item.getItemName(), "₹" + unitPrice, quantity, "₹" + itemTotal});
        }
        JLabel totalLabel = new JLabel("Total: ₹" + total);
        JButton checkoutBtn = new JButton("Checkout"); checkoutBtn.addActionListener(e -> checkout());
        JButton backBtn = new JButton("Back"); backBtn.addActionListener(e -> showMainMenu());
        JPanel southPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(); buttonPanel.add(checkoutBtn); buttonPanel.add(backBtn);
        southPanel.add(totalLabel, BorderLayout.NORTH); southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER); panel.add(southPanel, BorderLayout.SOUTH);
        mainPanel.add(panel, "Cart"); cardLayout.show(mainPanel, "Cart");
    }

    private void checkout() {
        if (cart.isEmpty()) { showMessage("Error", "Cart is empty!"); return; }
        int total = cart.stream().mapToInt(CartItem::getTotalPrice).sum();
        int delivery = 40; int finalTotal = total + delivery;
        int confirm = JOptionPane.showConfirmDialog(mainFrame,
                "Order Summary:\nItems: " + cart.size() + "\nFood Total: ₹" + total +
                        "\nDelivery: ₹" + delivery + "\nFinal Total: ₹" + finalTotal + "\n\nConfirm order?",
                "Confirm Order", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                for (CartItem item : cart) orderService.addOrder(loggedInUser, item.getItemName(), item.getTotalPrice());
                generateBill(finalTotal);
                showMessage("Success", "Order placed successfully!\nTotal: ₹" + finalTotal + "\nThank you for ordering!");
                cart.clear(); updateMiniCart(); showMainMenu();
            } catch (SQLException e) { showMessage("Error", "Failed to save order: " + e.getMessage());
            } catch (IOException e) { showMessage("Error", "Failed to generate bill: " + e.getMessage()); }
        }
    }

    private void generateBill(int finalTotal) throws IOException {
        String userHome = System.getProperty("user.home");
        String fileName = "Dishly_Order_Bill_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".txt";
        String filePath = userHome + "/Downloads/" + fileName;
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("=================================");
            writer.println("           DISHLY BILL           ");
            writer.println("=================================");
            writer.println("Customer: " + loggedInUser);
            writer.println("Date: " + new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date()));
            writer.println("Order ID: ORD" + System.currentTimeMillis());
            writer.println("File: " + fileName); writer.println("---------------------------------");
            writer.println("ITEMS ORDERED:"); writer.println("---------------------------------");
            for (CartItem item : cart) {
                writer.printf("%-20s x%-2d ₹%-5d%n", item.getItemName(), item.getQuantity(), item.getTotalPrice());
            }
            writer.println("---------------------------------");
            writer.printf("%-20s ₹%-5d%n", "Food Total:", finalTotal - 40);
            writer.printf("%-20s ₹%-5d%n", "Delivery:", 40);
            writer.printf("%-20s ₹%-5d%n", "Final Total:", finalTotal);
            writer.println("=================================");
            writer.println("     Thank you for ordering!     ");
            writer.println("=================================");
        }
        showMessage("Bill Downloaded", "📄 Bill saved to your Downloads folder!\n\nFile: " + fileName +
                "\nLocation: " + filePath + "\n\nYou can find it in your Downloads folder!");
    }

    private void viewOrders() {
        JPanel filterPanel = new JPanel(new FlowLayout());
        JLabel fromLabel = new JLabel("From:"); JLabel toLabel = new JLabel("To:");
        JTextField fromDate = new JTextField(10); fromDate.setToolTipText("YYYY-MM-DD");
        JTextField toDate = new JTextField(10); toDate.setToolTipText("YYYY-MM-DD");
        JButton filterBtn = new JButton("Filter"); JButton clearFilterBtn = new JButton("Show All");
        filterPanel.add(fromLabel); filterPanel.add(fromDate); filterPanel.add(toLabel);
        filterPanel.add(toDate); filterPanel.add(filterBtn); filterPanel.add(clearFilterBtn);

        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Item", "Price", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model); JLabel totalLabel = new JLabel("Total Spent: ₹0");
        JButton backBtn = new JButton("Back"); backBtn.addActionListener(e -> showMainMenu());

        loadOrdersWithFilter(model, totalLabel, null, null);
        filterBtn.addActionListener(e -> loadOrdersWithFilter(model, totalLabel, fromDate.getText().trim(), toDate.getText().trim()));
        clearFilterBtn.addActionListener(e -> { fromDate.setText(""); toDate.setText(""); loadOrdersWithFilter(model, totalLabel, null, null); });

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(totalLabel, BorderLayout.NORTH); southPanel.add(backBtn, BorderLayout.SOUTH);
        panel.add(filterPanel, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH); mainPanel.add(panel, "Orders"); cardLayout.show(mainPanel, "Orders");
    }

    private void loadOrdersWithFilter(DefaultTableModel model, JLabel totalLabel, String fromDate, String toDate) {
        model.setRowCount(0); List<String[]> orders; int total = 0;
        try {
            if (fromDate != null && !fromDate.isEmpty() && toDate != null && !toDate.isEmpty()) {
                orders = orderService.getOrdersByDateRange(loggedInUser, fromDate, toDate);
                total = orderService.getTotalAmountByDateRange(loggedInUser, fromDate, toDate);
            } else {
                orders = orderService.getUserOrders(loggedInUser);
                total = orderService.getTotalAmount(loggedInUser);
            }
            for (String[] order : orders) model.addRow(order);
            totalLabel.setText("Total Spent: ₹" + total);
        } catch (SQLException e) {
            showMessage("Error", "Failed to load orders: " + e.getMessage()); totalLabel.setText("Total Spent: ₹0");
        }
    }

    private void logout() { loggedInUser = null; cart.clear(); showLoginScreen(); }
    private void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(mainFrame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dishly());
    }
}