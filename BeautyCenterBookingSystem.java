import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class BeautyCenterBookingSystem extends JFrame {

    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);

    private final ArrayList<Service> catalog = new ArrayList<>();
    private final ArrayList<Booking> bookings = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Service", "Option", "Sessions", "Price", "Subtotal"}, 0
    );
    private final JLabel totalLabel = new JLabel("Total: 0 IQD");
    private final JCheckBox homeService = new JCheckBox("Home Service (+10,000 IQD)");
    private final JLabel basketBtn = new JLabel("Bookings (0)");
    private final JLabel status = new JLabel("Ready");

    public BeautyCenterBookingSystem() {
        setTitle("Beauty Center Booking System");
        setSize(860, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        seedData();

        // Top bar: navigation and live booking count
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        top.setBackground(new Color(15, 75, 72));

        JButton home = new JButton("Home");
        home.addActionListener(e -> layout.show(screens, "HOME"));

        JButton openBookings = new JButton("View Bookings");
        openBookings.addActionListener(e -> {
            refreshTable();
            layout.show(screens, "BOOKINGS");
        });

        basketBtn.setForeground(Color.WHITE);
        top.add(home);
        top.add(basketBtn);
        top.add(openBookings);
        add(top, BorderLayout.NORTH);

        // Screens for categories and bookings list
        screens.add(homeScreen(), "HOME");
        screens.add(categoryScreen("Skincare", "HOME"), "SKINCARE");
        screens.add(categoryScreen("Hair", "HOME"), "HAIR");
        screens.add(categoryScreen("Makeup", "HOME"), "MAKEUP");
        screens.add(categoryScreen("Packages", "HOME"), "PACKAGES");
        screens.add(bookingsScreen(), "BOOKINGS");
        add(screens, BorderLayout.CENTER);

        // Status bar for system feedback (HCI visibility of status)
        status.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(status, BorderLayout.SOUTH);
    }

    private void seedData() {
        catalog.add(new Service("Skincare", "Deep Facial", 25000, 4, new String[]{"Layla", "Noor"}));
        catalog.add(new Service("Skincare", "Glow Treatment", 35000, 4, new String[]{"Layla", "Sara"}));
        catalog.add(new Service("Hair", "Hair Styling", 20000, 5, new String[]{"Mona", "Huda"}));
        catalog.add(new Service("Hair", "Keratin Care", 60000, 3, new String[]{"Mona", "Huda"}));
        catalog.add(new Service("Makeup", "Party Makeup", 40000, 4, new String[]{"Zainab"}));
        catalog.add(new Service("Makeup", "Bridal Makeup", 90000, 2, new String[]{"Zainab"}));
        catalog.add(new Service("Packages", "Full Beauty Package", 75000, 3, new String[]{"Center Team"}));
    }

    private JPanel homeScreen() {
        JPanel p = new JPanel(new GridLayout(2, 2, 14, 14));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        p.add(catCard("Skincare", "SKINCARE"));
        p.add(catCard("Hair", "HAIR"));
        p.add(catCard("Makeup", "MAKEUP"));
        p.add(catCard("Packages", "PACKAGES"));
        return p;
    }

    private JButton catCard(String title, String target) {
        JButton b = new JButton(title);
        b.setFont(new Font("SansSerif", Font.BOLD, 18));
        b.addActionListener(e -> {
            layout.show(screens, target);
            status.setText("Opened " + title);
        });
        return b;
    }

    private JPanel categoryScreen(String cat, String backTarget) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JButton back = new JButton("<- Back");
        back.addActionListener(e -> layout.show(screens, backTarget));
        panel.add(back, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 8, 8));
        for (Service s : catalog) {
            if (!s.cat.equals(cat)) continue;

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
            JComboBox<String> opt = new JComboBox<>(s.options);
            JTextField qtyField = new JTextField("1", 3);
            JButton add = new JButton("Add");

            add.addActionListener(e -> {
                int qty;
                try {
                    qty = Integer.parseInt(qtyField.getText().trim());
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter a valid number.");
                    return;
                }
                if (qty <= 0 || qty > s.max) {
                    JOptionPane.showMessageDialog(this, "Sessions must be between 1 and " + s.max);
                    return;
                }
                bookings.add(new Booking(s, (String) opt.getSelectedItem(), qty));
                updateCount();
                status.setText("Added: " + s.name + " (" + qty + ")");
                JOptionPane.showMessageDialog(this, "Added to bookings.");
            });

            row.add(new JLabel(s.name + " (" + s.price + " IQD, max " + s.max + "):"));
            row.add(opt);
            row.add(new JLabel("Qty:"));
            row.add(qtyField);
            row.add(add);
            list.add(row);
        }

        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    private JPanel bookingsScreen() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton remove = new JButton("Remove Selected");
        remove.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r == -1) {
                JOptionPane.showMessageDialog(this, "Select a booking first.");
                return;
            }
            bookings.remove(r);
            refreshTable();
            status.setText("Removed selected booking.");
        });

        homeService.addActionListener(e -> calcTotal());

        JButton confirm = new JButton("Confirm Booking");
        confirm.addActionListener(e -> confirmOrder());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        bottom.add(remove);
        bottom.add(homeService);
        bottom.add(totalLabel);
        bottom.add(confirm);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Booking b : bookings) {
            int sub = b.service.price * b.qty;
            model.addRow(new Object[]{b.service.name, b.option, b.qty, b.service.price, sub});
        }
        updateCount();
        calcTotal();
    }

    private void updateCount() {
        int sum = 0;
        for (Booking b : bookings) sum += b.qty;
        basketBtn.setText("Bookings (" + sum + ")");
    }

    private void calcTotal() {
        int sum = 0;
        for (Booking b : bookings) sum += b.service.price * b.qty;
        if (!bookings.isEmpty() && homeService.isSelected()) sum += 10000;
        totalLabel.setText("Total: " + sum + " IQD");
    }

    private void confirmOrder() {
        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No bookings to confirm.");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Client Name:");
        if (name == null || name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.");
            return;
        }
        String phone = JOptionPane.showInputDialog(this, "Phone (11 digits):");
        if (phone == null || !phone.trim().matches("\\d{11}")) {
            JOptionPane.showMessageDialog(this, "Phone must be 11 digits.");
            return;
        }
        String[] methods = {"Cash at Center", "Zain Cash", "MasterCard"};
        String pay = (String) JOptionPane.showInputDialog(
                this, "Payment Method:", "Payment", JOptionPane.PLAIN_MESSAGE, null, methods, methods[0]
        );
        if (pay == null) return;

        JOptionPane.showMessageDialog(this,
                "Confirmed for " + name.trim() + "\nPayment: " + pay + "\n" + totalLabel.getText());
        bookings.clear();
        homeService.setSelected(false);
        refreshTable();
        layout.show(screens, "HOME");
        status.setText("Booking confirmed for " + name.trim());
    }

    private static class Service {
        String cat, name;
        int price, max;
        String[] options;
        Service(String cat, String name, int price, int max, String[] options) {
            this.cat = cat; this.name = name; this.price = price; this.max = max; this.options = options;
        }
    }

    private static class Booking {
        Service service;
        String option;
        int qty;
        Booking(Service service, String option, int qty) {
            this.service = service; this.option = option; this.qty = qty;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BeautyCenterBookingSystem().setVisible(true));
    }
}
