import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class MedicineTrackerGUI extends JFrame {
    private final MedicineDatabase db;
    private final JTable table;
    private final DefaultTableModel model;
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public MedicineTrackerGUI() {
        db = new MedicineDatabase();

        setTitle("Pharmacy Medicine Tracker");
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JLabel header = new JLabel("Pharmacy Medicine Manager", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID","Name","Manufacturer","Batch No","Expiry Date","Qty","Price"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(26);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            Color expired = new Color(231, 76, 60);
            Color expiring = new Color(243, 156, 18);
            Color safe = new Color(46, 204, 113);
            Color alternate = new Color(245,245,245);

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) return c;

                String expiryStr = (String) table.getModel().getValueAt(row, 4);
                try {
                    LocalDate expiry = LocalDate.parse(expiryStr, df);
                    long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
                    if (daysLeft < 0) {
                        c.setBackground(expired);
                        c.setForeground(Color.WHITE);
                    } else if (daysLeft <= 30) {
                        c.setBackground(expiring);
                        c.setForeground(Color.BLACK);
                    } else {
                        if (row % 2 == 0) {
                            c.setBackground(safe);
                            c.setForeground(Color.WHITE);
                        } else {
                            c.setBackground(alternate);
                            c.setForeground(Color.BLACK);
                        }
                    }
                } catch (Exception e) { 
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton addBtn = new JButton("Add Medicine");
        JButton expiringBtn = new JButton("View Expiring");
        bottom.add(addBtn);
        bottom.add(expiringBtn);
        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addMedicineDialog());
        expiringBtn.addActionListener(e -> showExpiringDialog());

        loadAllMedicines();
        showStartupExpiryAlert();
    }

    private void addMedicineDialog() {
        try {
            JTextField nameF = new JTextField();
            JTextField manufacturerF = new JTextField();
            JTextField batchF = new JTextField();
            JTextField expiryF = new JTextField("yyyy-MM-dd");
            JTextField qtyF = new JTextField();
            JTextField priceF = new JTextField();

            Object[] fields = {
                    "Name:", nameF,
                    "Manufacturer:", manufacturerF,
                    "Batch No:", batchF,
                    "Expiry Date (yyyy-MM-dd):", expiryF,
                    "Quantity:", qtyF,
                    "Price:", priceF
            };

            int result = JOptionPane.showConfirmDialog(this, fields, "Add Medicine", JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {

                String name = nameF.getText().trim();
                String manufacturer = manufacturerF.getText().trim();
                String batch = batchF.getText().trim();
                String expiry = expiryF.getText().trim();
                int qty = Integer.parseInt(qtyF.getText().trim());
                double price = Double.parseDouble(priceF.getText().trim());

                LocalDate expDate = LocalDate.parse(expiry, df);
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expDate);

                if (daysLeft < 0) {
                    int confirm = JOptionPane.showConfirmDialog(this,
                            "This medicine is already expired.\nDo you still want to add it?",
                            "Expired Medicine",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm != JOptionPane.YES_OPTION) return;
                }

                db.addMedicine(name, manufacturer, batch, expiry, qty, price);
                loadAllMedicines();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input. Please check expiry date format or numeric values.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAllMedicines() {
        model.setRowCount(0);
        List<Medicine> list = db.getAllMedicines();
        for (Medicine m : list) {
            model.addRow(new Object[]{
                    m.getId(), m.getName(), m.getManufacturer(), m.getBatchNo(), m.getExpiryDate(), m.getQuantity(), m.getPrice()
            });
        }
    }

    private void showStartupExpiryAlert() {
        List<Medicine> all = db.getAllMedicines();
        int count = 0;
        StringBuilder sb = new StringBuilder();
        for (Medicine m : all) {
            try {
                LocalDate expiry = LocalDate.parse(m.getExpiryDate(), df);
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiry);
                if (daysLeft <= 30) {
                    count++;
                    sb.append(m.getName()).append(" — Exp: ").append(m.getExpiryDate())
                            .append(" (").append(daysLeft).append(" days left)\n");
                }
            } catch (Exception ignored) {}
        }
        if (count > 0) {
            int choice = JOptionPane.showOptionDialog(this,
                    "There are " + count + " medicine(s) nearing expiry.\nWould you like to view them?",
                    "Expiry Alert",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    new String[]{"View", "Later"},
                    "View");
            if (choice == JOptionPane.YES_OPTION) {
                showExpiringDialog();
            }
        }
    }

    private void showExpiringDialog() {
        List<Medicine> all = db.getAllMedicines();
        DefaultTableModel expModel = new DefaultTableModel(new String[]{"Name","Expiry Date","Days Left","Qty"}, 0);
        LocalDate today = LocalDate.now();
        for (Medicine m : all) {
            try {
                LocalDate expiry = LocalDate.parse(m.getExpiryDate(), df);
                long daysLeft = ChronoUnit.DAYS.between(today, expiry);
                if (daysLeft <= 30) {
                    expModel.addRow(new Object[]{m.getName(), m.getExpiryDate(), daysLeft, m.getQuantity()});
                }
            } catch (Exception ignored) {}
        }

        if (expModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No medicines expiring within 30 days.", "Good", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JTable expTable = new JTable(expModel);
        JScrollPane scroll = new JScrollPane(expTable);
        scroll.setPreferredSize(new Dimension(600,300));
        JOptionPane.showMessageDialog(this, scroll, "Expiring Medicines", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MedicineTrackerGUI().setVisible(true));
    }
}
