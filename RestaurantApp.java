
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RestaurantApp extends JFrame {

    private final Color ORANGE = new Color(239, 125, 45);
    private final Color RED = new Color(205, 65, 48);
    private final Color CREAM = new Color(255, 247, 235);
    private final Color DARK = new Color(65, 45, 35);

    private DefaultTableModel model;
    private JTable cartTable;
    private JLabel totalLabel;
    private JLabel orderCountLabel;
    private JLabel revenueLabel;

    private double total = 0;

    public RestaurantApp() {

        setTitle("SmartServe - Restaurant Management");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CREAM);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(RED);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel heading = new JLabel("🍔 SMARTSERVE");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Restaurant Ordering System");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(Color.WHITE);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(heading);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, Admin!");
        welcome.setFont(new Font("Arial", Font.BOLD, 17));
        welcome.setForeground(Color.WHITE);
        header.add(welcome, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(CREAM);
        main.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // DASHBOARD SUMMARY
        JPanel summary = new JPanel(new GridLayout(1, 2, 15, 0));
        summary.setBackground(CREAM);

        orderCountLabel = new JLabel("Total Orders: 0");
        revenueLabel = new JLabel("Revenue: Rs. 0.00");

        summary.add(createSummaryCard("📦 Orders", orderCountLabel));
        summary.add(createSummaryCard("💰 Revenue", revenueLabel));

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setBackground(CREAM);
        left.add(summary, BorderLayout.NORTH);

        // MENU
        JLabel menuTitle = new JLabel("🍕 Our Food Menu");
        menuTitle.setFont(new Font("Arial", Font.BOLD, 23));
        menuTitle.setForeground(DARK);

        JPanel menuArea = new JPanel(new BorderLayout(0, 12));
        menuArea.setBackground(CREAM);
        menuArea.add(menuTitle, BorderLayout.NORTH);

        JPanel menuCards = new JPanel(new GridLayout(0, 2, 12, 12));
        menuCards.setBackground(CREAM);

        JScrollPane menuScroll = new JScrollPane(menuCards);
        menuScroll.setBorder(null);
        menuScroll.getViewport().setBackground(CREAM);

        menuArea.add(menuScroll, BorderLayout.CENTER);
        left.add(menuArea, BorderLayout.CENTER);

        // CART
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 215, 195)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel cartTitle = new JLabel("🛒 Your Cart");
        cartTitle.setFont(new Font("Arial", Font.BOLD, 22));
        cartTitle.setForeground(DARK);

        right.add(cartTitle, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"ID", "Item", "Price", "Qty", "Subtotal"}, 0
        );

        cartTable = new JTable(model);
        cartTable.setRowHeight(30);
        cartTable.setFont(new Font("Arial", Font.PLAIN, 13));
        cartTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel cartBottom = new JPanel(new GridLayout(3, 1, 5, 8));
        cartBottom.setBackground(Color.WHITE);

        totalLabel = new JLabel("Total: Rs. 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 21));
        totalLabel.setForeground(RED);

        JButton removeButton = createButton("Remove Selected Item", DARK);
        JButton placeButton = createButton("PLACE ORDER", ORANGE);
        JButton historyButton = createButton("ORDER HISTORY", RED);

        removeButton.addActionListener(e -> removeSelectedItem());
        placeButton.addActionListener(e -> placeOrder());
        historyButton.addActionListener(e -> showHistory());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setBackground(Color.WHITE);
        buttons.add(removeButton);
        buttons.add(placeButton);

        cartBottom.add(totalLabel);
        cartBottom.add(buttons);
        cartBottom.add(historyButton);

        right.add(cartBottom, BorderLayout.SOUTH);

        main.add(left, BorderLayout.CENTER);
        main.add(right, BorderLayout.EAST);

        right.setPreferredSize(new Dimension(430, 0));

        add(main, BorderLayout.CENTER);

        loadMenu(menuCards);
        updateSummary();

        setVisible(true);
    }

    private JPanel createSummaryCard(String title, JLabel value) {

        JPanel card = new JPanel(new GridLayout(2, 1, 0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 215, 195)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 14));
        heading.setForeground(ORANGE);

        value.setFont(new Font("Arial", Font.BOLD, 18));
        value.setForeground(DARK);

        card.add(heading);
        card.add(value);

        return card;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void loadMenu(JPanel menuCards) {

        menuCards.removeAll();

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT item_id, item_name, price " +
                 "FROM menu_items WHERE available = TRUE"
             )) {

            while (rs.next()) {

                int id = rs.getInt("item_id");
                String name = rs.getString("item_name");
                double price = rs.getDouble("price");

                menuCards.add(createFoodCard(id, name, price));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        menuCards.revalidate();
        menuCards.repaint();
    }

    private JPanel createFoodCard(int id, String name, double price) {

        JPanel card = new JPanel(new BorderLayout(5, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(235, 215, 195)),
            BorderFactory.createEmptyBorder(15, 12, 15, 12)
        ));

        JLabel emoji = new JLabel(getFoodEmoji(name), JLabel.CENTER);
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 43));

        JLabel foodName = new JLabel(name, JLabel.CENTER);
        foodName.setFont(new Font("Arial", Font.BOLD, 17));
        foodName.setForeground(DARK);

        JLabel foodPrice = new JLabel(
            String.format("Rs. %.2f", price), JLabel.CENTER
        );
        foodPrice.setFont(new Font("Arial", Font.BOLD, 15));
        foodPrice.setForeground(RED);

        JButton addButton = createButton("+ ADD TO CART", ORANGE);
        addButton.addActionListener(e -> addToCart(id, name, price));

        JPanel details = new JPanel(new GridLayout(2, 1, 0, 5));
        details.setBackground(Color.WHITE);
        details.add(foodName);
        details.add(foodPrice);

        card.add(emoji, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        card.add(addButton, BorderLayout.SOUTH);

        return card;
    }

    private String getFoodEmoji(String name) {

        String item = name.toLowerCase();

        if (item.contains("burger")) return "🍔";
        if (item.contains("pizza")) return "🍕";
        if (item.contains("fries")) return "🍟";
        if (item.contains("coffee")) return "☕";

        return "🍽️";
    }

    private void addToCart(int id, String name, double price) {

        String input = JOptionPane.showInputDialog(
            this, "Enter quantity for " + name + ":"
        );

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input);

            if (quantity <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Quantity must be greater than zero."
                );
                return;
            }

            double subtotal = price * quantity;

            model.addRow(new Object[]{
                id, name, price, quantity, subtotal
            });

            total += subtotal;
            updateTotal();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid quantity."
            );
        }
    }

    private void removeSelectedItem() {

        int selected = cartTable.getSelectedRow();

        if (selected == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select an item to remove."
            );
            return;
        }

        double subtotal = ((Number) model.getValueAt(
            selected, 4
        )).doubleValue();

        total -= subtotal;
        model.removeRow(selected);

        updateTotal();
    }

    private void updateTotal() {

        totalLabel.setText(String.format("Total: Rs. %.2f", total));
    }

    private void updateSummary() {

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT COUNT(*) AS orders_count, " +
                 "COALESCE(SUM(total_amount), 0) AS revenue " +
                 "FROM orders"
             )) {

            if (rs.next()) {
                orderCountLabel.setText(
                    "Total Orders: " + rs.getInt("orders_count")
                );

                revenueLabel.setText(
                    String.format(
                        "Revenue: Rs. %.2f",
                        rs.getDouble("revenue")
                    )
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void placeOrder() {

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            String.format("Confirm order of Rs. %.2f?", total),
            "Confirm Order",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int orderId;

                try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (total_amount) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS
                )) {

                    ps.setDouble(1, total);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException("Order ID not generated.");
                        }

                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO order_items " +
                    "(order_id, item_id, quantity, unit_price) " +
                    "VALUES (?, ?, ?, ?)"
                )) {

                    for (int i = 0; i < model.getRowCount(); i++) {

                        ps.setInt(1, orderId);
                        ps.setInt(2, (Integer) model.getValueAt(i, 0));
                        ps.setInt(3, (Integer) model.getValueAt(i, 3));
                        ps.setDouble(4, (Double) model.getValueAt(i, 2));

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this,
                    "🎉 Order placed successfully!\nOrder ID: " + orderId
                );

                model.setRowCount(0);
                total = 0;
                updateTotal();
                updateSummary();

            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Order failed: " + e.getMessage()
            );
        }
    }

    private void showHistory() {

        StringBuilder history = new StringBuilder();

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT order_id, order_time, total_amount, status " +
                 "FROM orders ORDER BY order_id DESC"
             )) {

            while (rs.next()) {

                history.append("Order ID: ")
                    .append(rs.getInt("order_id"))
                    .append("\nDate: ")
                    .append(rs.getTimestamp("order_time"))
                    .append("\nTotal: Rs. ")
                    .append(rs.getDouble("total_amount"))
                    .append("\nStatus: ")
                    .append(rs.getString("status"))
                    .append("\n-------------------------\n");
            }

            if (history.length() == 0) {
                history.append("No previous orders.");
            }

            JTextArea area = new JTextArea(history.toString(), 18, 35);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));

            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "SmartServe - Order History",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(RestaurantApp::new);
    }
}
