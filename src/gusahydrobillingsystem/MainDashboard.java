package gusahydrobillingsystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;

public class MainDashboard extends javax.swing.JFrame {
 // ============================
 // FIELDS / VARIABLES
 // ============================
   private String loggedUser;
   private String userRole;
   private String fullName;

   private JTable customerTable;
   private JTable billsTable;

   private JButton btnAddCustomer, btnEditCustomer;
   private JLabel lblTotalCustomers;
   private JButton btnAddBill, btnEditBill, btnDeleteBill;

   private ArrayList<Customer> customerList = new ArrayList<>();
   private ArrayList<MeterReading> meterReadingList = new ArrayList<>();
   private ArrayList<Bills> billsList = new ArrayList<>();
    
 // ============================
 // CONSTRUCTORS
 // ============================
public MainDashboard(String username, String role, String fullname) {
    initComponents();
    this.customerTable = jcustomerTable;
    this.billsTable = jbillsTable;
    this.loggedUser = username;
    this.userRole = role;
    this.fullName = fullname;

    setExtendedState(JFrame.MAXIMIZED_BOTH);
    setLocationRelativeTo(null);
    setResizable(false);

    showRoleBasedButtons();
    jLabel1.setText("Welcome, " + username + " (" + role + ")");
    jTabbedPane1.setSelectedIndex(0);

    // ✅ Load bills for everyone
    loadBillsTable();

    if (!"Customer".equals(userRole)) {
        loadCustomerTable();
        loadMeterReadingTable();
        loadUserManagementTable();
    }
    }
public MainDashboard() {
        initComponents();
        this.customerTable = jcustomerTable;
        this.billsTable = jbillsTable;

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setResizable(false);

        hideAllMenu();
        jTabbedPane1.setSelectedIndex(0);
    }
    @Override
public void addNotify() {
        super.addNotify();
        jTabbedPane1.setSelectedIndex(0);
    }
 // ============================
 // ROLE-BASED MENU MANAGEMENT
 // ============================
private void hideAllMenu() {
        jcustomer.setVisible(false);
        jmetereading.setVisible(false);
        jbills.setVisible(false);
        jreport.setVisible(false);
        jusermanagement.setVisible(false);
        jlogout.setVisible(false);
    }
private void showRoleBasedButtons() {
        hideAllMenu();
        for (int i = 0; i < jTabbedPane1.getTabCount(); i++)
            jTabbedPane1.setEnabledAt(i, false);

        switch (userRole) {
            case "Customer":
                jbills.setVisible(true);
                jlogout.setVisible(true);
                while (jTabbedPane1.getTabCount() > 0) jTabbedPane1.removeTabAt(0);
                jTabbedPane1.addTab("Bills", jPanel4);
                jTabbedPane1.setSelectedIndex(0);
                break;
            case "BillingStaff":
                jcustomer.setVisible(true);
                jmetereading.setVisible(true);
                jbills.setVisible(true);
                jreport.setVisible(true);
                jlogout.setVisible(true);
                for (int i = 0; i < 4; i++) jTabbedPane1.setEnabledAt(i, true);
                jTabbedPane1.setSelectedIndex(0);
                break;
            case "SystemAdmin":
            case "HeadAdmin":
                jcustomer.setVisible(true);
                jmetereading.setVisible(true);
                jbills.setVisible(true);
                jreport.setVisible(true);
                jusermanagement.setVisible(true);
                jlogout.setVisible(true);
                for (int i = 0; i < jTabbedPane1.getTabCount(); i++)
                    jTabbedPane1.setEnabledAt(i, true);
                jTabbedPane1.setSelectedIndex(0);
                break;
            default:
                JOptionPane.showMessageDialog(this, "Unknown role: " + userRole);
                break;
        }
    }


 // ============================
 // CUSTOMER POP-UP DIALOG
 // ============================
private void showCustomerDialog(String mode, String customerId) {
        JDialog dialog = new JDialog(this, mode + " Customer", true);
        dialog.setSize(450, 500);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(10, 2, 10, 10));

        // Labels & Fields
        JLabel lblName = new JLabel("Full Name:");
        JTextField txtName = new JTextField();
        JLabel lblEmail = new JLabel("Email Address:");
        JTextField txtEmail = new JTextField();
        JLabel lblAddress = new JLabel("Address:");
        JTextField txtAddress = new JTextField();
        JLabel lblContact = new JLabel("Contact Number:");
        JTextField txtContact = new JTextField();
        JLabel lblUsername = new JLabel("Username:");
        JTextField txtUsername = new JTextField();
        JLabel lblPassword = new JLabel("Password:");
        JPasswordField txtPassword = new JPasswordField();
        JCheckBox chkShowPassword = new JCheckBox("Show Password");

        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        final String[] originalFullName = {""};

        // Show password toggle
        chkShowPassword.addActionListener(e -> txtPassword.setEchoChar(
            chkShowPassword.isSelected() ? (char)0 : '•'));

        // Load data if Edit
        try (Connection conn = DatabaseConnection.connectDB()) {
            if ("Edit".equals(mode) && conn != null) {
                String fullNameInput = JOptionPane.showInputDialog(this, 
                    "Enter the full name of the customer to edit:", "Edit Customer", JOptionPane.QUESTION_MESSAGE);
                if (fullNameInput == null || fullNameInput.trim().isEmpty()) return;

                String sql = "SELECT * FROM customers WHERE full_name = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, fullNameInput.trim());
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, "Customer not found.");
                    return;
                }

                txtName.setText(rs.getString("full_name"));
                txtEmail.setText(rs.getString("email_address"));
                txtAddress.setText(rs.getString("address"));
                txtContact.setText(rs.getString("contact_number"));
                originalFullName[0] = rs.getString("full_name");

                String sqlUser = "SELECT * FROM users WHERE full_name = ?";
                PreparedStatement psUser = conn.prepareStatement(sqlUser);
                psUser.setString(1, originalFullName[0]);
                ResultSet rsUser = psUser.executeQuery();
                if (rsUser.next()) {
                    txtUsername.setText(rsUser.getString("username"));
                    txtPassword.setText(rsUser.getString("password"));
                    txtEmail.setText(rsUser.getString("email_address"));
                    txtContact.setText(rsUser.getString("contact_number"));
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Error loading data: " + ex.getMessage());
            return;
        }

        // Save button logic
        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String address = txtAddress.getText().trim();
            String contact = txtContact.getText().trim();
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (name.isEmpty() || email.isEmpty() || address.isEmpty() || contact.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.");
                return;
            }

            try (Connection conn = DatabaseConnection.connectDB()) {
                if (conn == null) { JOptionPane.showMessageDialog(dialog, "Database connection failed."); return; }

                if ("Add".equals(mode)) {
                    String accNum = "ACC-" + java.time.LocalDate.now().toString().replace("-", "") + "-" + (int)(Math.random() * 900 + 100);
                    String sqlCustomer = "INSERT INTO customers (account_number, full_name, email_address, address, contact_number) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement ps = conn.prepareStatement(sqlCustomer, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, accNum);
                    ps.setString(2, name);
                    ps.setString(3, email);
                    ps.setString(4, address);
                    ps.setString(5, contact);
                    ps.executeUpdate();

                    String sqlUser = "INSERT INTO users (full_name, username, password, email_address, contact_number, role) VALUES (?, ?, ?, ?, ?, ?)";
                    PreparedStatement psUser = conn.prepareStatement(sqlUser);
                    psUser.setString(1, name);
                    psUser.setString(2, username);
                    psUser.setString(3, password);
                    psUser.setString(4, email);
                    psUser.setString(5, contact);
                    psUser.setString(6, "Customer");
                    psUser.executeUpdate();

                    JOptionPane.showMessageDialog(dialog, "Customer and user account added successfully!");
                } else {
                    String sqlUpdateCustomer = "UPDATE customers SET full_name=?, email_address=?, address=?, contact_number=? WHERE full_name=?";
                    PreparedStatement ps = conn.prepareStatement(sqlUpdateCustomer);
                    ps.setString(1, name);
                    ps.setString(2, email);
                    ps.setString(3, address);
                    ps.setString(4, contact);
                    ps.setString(5, originalFullName[0]);
                    ps.executeUpdate();

                    String sqlUpdateUser = "UPDATE users SET full_name=?, username=?, password=?, email_address=?, contact_number=? WHERE full_name=?";
                    PreparedStatement psUser = conn.prepareStatement(sqlUpdateUser);
                    psUser.setString(1, name);
                    psUser.setString(2, username);
                    psUser.setString(3, password);
                    psUser.setString(4, email);
                    psUser.setString(5, contact);
                    psUser.setString(6, originalFullName[0]);
                    psUser.executeUpdate();

                    JOptionPane.showMessageDialog(dialog, "Customer and user account updated successfully!");
                }

                loadCustomerTable();
                dialog.dispose();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "SQL Error: " + ex.getMessage());
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        dialog.add(lblName); dialog.add(txtName);
        dialog.add(lblEmail); dialog.add(txtEmail);
        dialog.add(lblAddress); dialog.add(txtAddress);
        dialog.add(lblContact); dialog.add(txtContact);
        dialog.add(lblUsername); dialog.add(txtUsername);
        dialog.add(lblPassword); dialog.add(txtPassword);
        dialog.add(new JLabel()); dialog.add(chkShowPassword);
        dialog.add(btnSave); dialog.add(btnCancel);

        dialog.setVisible(true);
    }

// ===============================================================
//  LOAD TABLES
// ===============================================================
private void loadCustomerTable() {
     customerList.clear();
        try (Connection conn = DatabaseConnection.connectDB()) {
            String sql = "SELECT * FROM customers";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Customer cust = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("account_number"),
                        rs.getString("full_name"),
                        rs.getString("email_address"),
                        rs.getString("address"),
                        rs.getString("contact_number")
                );
                customerList.add(cust);
            }

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Customer ID");
            model.addColumn("Account Number");
            model.addColumn("Full Name");
            model.addColumn("Email Address");
            model.addColumn("Address");
            model.addColumn("Contact Number");

            for (Customer c : customerList) {
                model.addRow(new Object[]{
                        c.getCustomerId(),
                        c.getAccountNumber(),
                        c.getFullName(),
                        c.getEmail(),
                        c.getAddress(),
                        c.getContact()
                });
            }
            jcustomerTable.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load customers: " + e.getMessage());
        }
    }

private void loadMeterReadingTable() {
    meterReadingList.clear();
        try (Connection conn = DatabaseConnection.connectDB()) {
            String sql = "SELECT mr.reading_id, mr.customer_id, c.full_name AS customer_name, " +
                    "mr.reading_date, mr.previous_reading, mr.current_reading, mr.consumption, " +
                    "u.username AS recorder_name " +
                    "FROM meter_reading mr " +
                    "LEFT JOIN customers c ON mr.customer_id = c.customer_id " +
                    "LEFT JOIN users u ON mr.recorded_by = u.user_id ORDER BY mr.reading_id DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                MeterReading mr = new MeterReading(
                        rs.getInt("reading_id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name") != null ? rs.getString("customer_name") : "Unknown",
                        rs.getDate("reading_date"),
                        rs.getDouble("previous_reading"),
                        rs.getDouble("current_reading"),
                        rs.getDouble("consumption"),
                        rs.getString("recorder_name") != null ? rs.getString("recorder_name") : "Unknown"
                );
                meterReadingList.add(mr);
            }

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Reading ID");
            model.addColumn("Customer ID");
            model.addColumn("Customer Name");
            model.addColumn("Reading Date");
            model.addColumn("Previous Reading");
            model.addColumn("Current Reading");
            model.addColumn("Consumption");
            model.addColumn("Recorded By");

            for (MeterReading m : meterReadingList) {
                model.addRow(new Object[]{
                        m.getReadingId(),
                        m.getCustomerId(),
                        m.getCustomerName(),
                        m.getReadingDate(),
                        m.getPreviousReading(),
                        m.getCurrentReading(),
                        m.getConsumption(),
                        m.getRecordedBy()
                });
            }
            jmeterreadingtable.setModel(model);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load meter readings: " + e.getMessage());
        }
    }
// METER READING DIALOG (ADD / EDIT)
// ==============================
private void showMeterReadingDialog(String mode, Integer readingId) {
    JDialog dialog = new JDialog(this, mode + " Meter Reading", true);
    dialog.setSize(450, 350);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;

    JLabel lblCustomerName = new JLabel("Customer Name:");
    JTextField txtCustomerName = new JTextField(20);
    JLabel lblCustomerId = new JLabel("Customer ID:");
    JTextField txtCustomerId = new JTextField(20);
    txtCustomerId.setEditable(false); // auto-filled

    JLabel lblDate = new JLabel("Reading Date (YYYY-MM-DD):");
    JTextField txtDate = new JTextField(20);
    JLabel lblPrevious = new JLabel("Previous Reading:");
    JTextField txtPrevious = new JTextField(20);
    JLabel lblCurrent = new JLabel("Current Reading:");
    JTextField txtCurrent = new JTextField(20);
    JLabel lblConsumption = new JLabel("Consumption:");
    JTextField txtConsumption = new JTextField(20);
    txtConsumption.setEditable(false); // auto-calculate

    JButton btnSave = new JButton("Save");
    JButton btnCancel = new JButton("Cancel");

    // Auto-fill Customer ID when Name changes
    txtCustomerName.addFocusListener(new FocusAdapter() {
        @Override
        public void focusLost(FocusEvent e) {
            if (!txtCustomerName.getText().trim().isEmpty()) {
                int custId = getCustomerIdByName(txtCustomerName.getText().trim());
                if (custId != 0) txtCustomerId.setText(String.valueOf(custId));
                else txtCustomerId.setText("");
            } else {
                txtCustomerId.setText("");
            }
        }
    });

    // Auto-calculate consumption
    KeyAdapter calcConsumption = new KeyAdapter() {
        @Override
public void keyReleased(KeyEvent e) {
            try {
                double prev = Double.parseDouble(txtPrevious.getText().trim());
                double curr = Double.parseDouble(txtCurrent.getText().trim());
                txtConsumption.setText(String.valueOf(curr - prev));
            } catch (NumberFormatException ex) {
                txtConsumption.setText("");
            }
        }
    };
    txtPrevious.addKeyListener(calcConsumption);
    txtCurrent.addKeyListener(calcConsumption);

    // Load Edit data if needed
    if ("Edit".equals(mode) && readingId != null) {
        try (Connection conn = DatabaseConnection.connectDB()) {
            if (conn != null) {
                String sql = "SELECT * FROM meter_reading WHERE reading_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, readingId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int custId = rs.getInt("customer_id");
                    txtCustomerId.setText(String.valueOf(custId));
                    txtCustomerName.setText(getCustomerName(custId));
                    txtDate.setText(rs.getDate("reading_date").toString());
                    txtPrevious.setText(String.valueOf(rs.getDouble("previous_reading")));
                    txtCurrent.setText(String.valueOf(rs.getDouble("current_reading")));
                    txtConsumption.setText(String.valueOf(rs.getDouble("consumption")));
                } else {
                    JOptionPane.showMessageDialog(this, "Meter reading not found.");
                    dialog.dispose();
                    return;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
            dialog.dispose();
            return;
        }
    }

    // Layout
    gbc.gridx = 0; gbc.gridy = 0; dialog.add(lblCustomerName, gbc);
    gbc.gridx = 1; dialog.add(txtCustomerName, gbc);
    gbc.gridx = 0; gbc.gridy = 1; dialog.add(lblCustomerId, gbc);
    gbc.gridx = 1; dialog.add(txtCustomerId, gbc);
    gbc.gridx = 0; gbc.gridy = 2; dialog.add(lblDate, gbc);
    gbc.gridx = 1; dialog.add(txtDate, gbc);
    gbc.gridx = 0; gbc.gridy = 3; dialog.add(lblPrevious, gbc);
    gbc.gridx = 1; dialog.add(txtPrevious, gbc);
    gbc.gridx = 0; gbc.gridy = 4; dialog.add(lblCurrent, gbc);
    gbc.gridx = 1; dialog.add(txtCurrent, gbc);
    gbc.gridx = 0; gbc.gridy = 5; dialog.add(lblConsumption, gbc);
    gbc.gridx = 1; dialog.add(txtConsumption, gbc);
    gbc.gridx = 0; gbc.gridy = 6; dialog.add(btnSave, gbc);
    gbc.gridx = 1; dialog.add(btnCancel, gbc);

    btnSave.addActionListener(e -> {
        try (Connection conn = DatabaseConnection.connectDB()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(dialog, "Database connection failed.");
                return;
            }

            int custId = Integer.parseInt(txtCustomerId.getText().trim());
            java.sql.Date readingDate = java.sql.Date.valueOf(txtDate.getText().trim());
            double prev = Double.parseDouble(txtPrevious.getText().trim());
            double curr = Double.parseDouble(txtCurrent.getText().trim());

            if ("Add".equals(mode)) {
                String sql = "INSERT INTO meter_reading (customer_id, reading_date, previous_reading, current_reading, recorded_by) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, custId);
                ps.setDate(2, readingDate);
                ps.setDouble(3, prev);
                ps.setDouble(4, curr);
                ps.setInt(5, getLoggedUserId());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Meter reading added successfully!");
            } else { 
                String sql = "UPDATE meter_reading SET customer_id=?, reading_date=?, previous_reading=?, current_reading=? WHERE reading_id=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, custId);
                ps.setDate(2, readingDate);
                ps.setDouble(3, prev);
                ps.setDouble(4, curr);
                ps.setInt(5, readingId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Meter reading updated successfully!");
            }

            loadMeterReadingTable();
            dialog.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
        }
    });

    btnCancel.addActionListener(e -> dialog.dispose());
    dialog.setVisible(true);
}
 // ============================
 // HELPER FUNCTIONS
 // ============================
private String getCustomerName(int customerId) {
    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) return "";
        String sql = "SELECT full_name FROM customers WHERE customer_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, customerId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getString("full_name");
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return "";
}
//function to get current logged-in user_id
private int getCustomerIdByName(String customerName) {
        try (Connection conn = DatabaseConnection.connectDB()) {
            String sql = "SELECT customer_id FROM customers WHERE full_name=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, customerName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("customer_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
}
private int getLoggedUserId() {
    if (loggedUser == null || loggedUser.trim().isEmpty()) return 0;
        try (Connection conn = DatabaseConnection.connectDB()) {
            String sql = "SELECT user_id FROM users WHERE username=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, loggedUser.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("user_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

// ============================
// LOAD TABLE
// ============================
private void loadBillsTable() {
    billsList.clear();
    try (Connection conn = DatabaseConnection.connectDB()) {
        String sql;
        PreparedStatement ps;

        if ("Customer".equals(userRole)) {
            // Only show bills for the logged-in customer
            sql = "SELECT b.bill_id, b.customer_id, c.full_name AS customer_name, b.reading_id, " +
                  "b.bill_date, b.due_date, b.total_amount, b.status, u.username AS generated_by " +
                  "FROM bills b " +
                  "LEFT JOIN customers c ON b.customer_id = c.customer_id " +
                  "LEFT JOIN users u ON b.generated_by = u.user_id " +
                  "WHERE c.email_address = (SELECT email_address FROM users WHERE username=?) " +
                  "ORDER BY b.bill_id DESC";
            ps = conn.prepareStatement(sql);
            ps.setString(1, loggedUser);
        } else {
            // Staff/Admin sees all bills
            sql = "SELECT b.bill_id, b.customer_id, c.full_name AS customer_name, b.reading_id, " +
                  "b.bill_date, b.due_date, b.total_amount, b.status, u.username AS generated_by " +
                  "FROM bills b " +
                  "LEFT JOIN customers c ON b.customer_id = c.customer_id " +
                  "LEFT JOIN users u ON b.generated_by = u.user_id " +
                  "ORDER BY b.bill_id DESC";
            ps = conn.prepareStatement(sql);
        }

        ResultSet rs = ps.executeQuery();
        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("Bill ID");
        model.addColumn("Customer ID");
        model.addColumn("Customer Name");
        model.addColumn("Reading ID");
        model.addColumn("Bill Date");
        model.addColumn("Due Date");
        model.addColumn("Total Amount");
        model.addColumn("Status");
        model.addColumn("Generated By");

        while (rs.next()) {
            Bills bill = new Bills(
                    rs.getInt("bill_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("reading_id"),
                    rs.getString("bill_date"),
                    rs.getString("due_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("status"),
                    rs.getString("generated_by")
            );
            billsList.add(bill);

            model.addRow(new Object[]{
                    bill.getBillId(),
                    bill.getCustomerId(),
                    rs.getString("customer_name") != null ? rs.getString("customer_name") : "Unknown",
                    bill.getReadingId(),
                    bill.getBillDate(),
                    bill.getDueDate(),
                    bill.getTotalAmount(),
                    bill.getStatus(),
                    bill.getGeneratedBy()
            });
        }

        jbillsTable.setModel(model);

        // ✅ Removed btnAddBill, btnEditBill, btnDeleteBill references

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Failed to load bills: " + e.getMessage());
    }
    }
private void loadUserManagementTable() {
    DefaultTableModel model = new DefaultTableModel(
        new String[]{"User ID", "Username", "Password", "Full Name", "Email Address", "Contact Number", "Role", "Status"},
        0 // start with 0 rows
    );

    try (Connection conn = DatabaseConnection.connectDB();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery("SELECT user_id, username, password, full_name, email_address, contact_number, role, status FROM users")) {

        while (rs.next()) {
            Object[] row = {
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("full_name"),
                rs.getString("email_address"),
                rs.getString("contact_number"),
                rs.getString("role"),
                rs.getString("status") // ✅ Only this stays visible
            };
            model.addRow(row);
        }

        jusermanagementtable.setModel(model); // ✅ apply model to your table

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "❌ Error loading users: " + e.getMessage());
    }

}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jlogout = new javax.swing.JButton();
        jcustomer = new javax.swing.JButton();
        jmetereading = new javax.swing.JButton();
        jbills = new javax.swing.JButton();
        jreport = new javax.swing.JButton();
        jusermanagement = new javax.swing.JButton();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jcustomerpanel = new javax.swing.JPanel();
        jaddcustomer = new javax.swing.JButton();
        jedit = new javax.swing.JButton();
        jdelete = new javax.swing.JButton();
        jsearchbutton = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jcustomerTable = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jmeterreadingtable = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        jaddbutton2 = new javax.swing.JButton();
        jeditbutton2 = new javax.swing.JButton();
        jsearchbutton2 = new javax.swing.JButton();
        jdeletebutton2 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jgeneratebills = new javax.swing.JButton();
        jeditbills = new javax.swing.JButton();
        jsearchbills = new javax.swing.JButton();
        jScrollPane4 = new javax.swing.JScrollPane();
        jbillsTable = new javax.swing.JTable();
        jprintbills = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jusermanagementtable = new javax.swing.JTable();
        jaddaccount = new javax.swing.JButton();
        jeditaccount = new javax.swing.JButton();
        jsearchaccount = new javax.swing.JButton();
        jdeleteaccount = new javax.swing.JButton();
        jstatus = new javax.swing.JButton();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 204, 255));

        jLabel1.setBackground(new java.awt.Color(51, 204, 255));
        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Welcome, User!");
        jLabel1.setOpaque(true);

        jlogout.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jlogout.setText("LOGOUT");
        jlogout.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jlogout.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jlogoutComponentShown(evt);
            }
        });
        jlogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jlogoutActionPerformed(evt);
            }
        });

        jcustomer.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jcustomer.setText("CUSTOMERS");
        jcustomer.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jcustomer.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jcustomerComponentShown(evt);
            }
        });
        jcustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jcustomerActionPerformed(evt);
            }
        });

        jmetereading.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jmetereading.setText("METER READING");
        jmetereading.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jmetereading.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jmetereadingComponentShown(evt);
            }
        });
        jmetereading.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jmetereadingActionPerformed(evt);
            }
        });

        jbills.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jbills.setText("BILLS");
        jbills.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jbills.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jbillsComponentShown(evt);
            }
        });
        jbills.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jbillsActionPerformed(evt);
            }
        });

        jreport.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jreport.setText("REPORTS");
        jreport.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jreport.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jreportComponentShown(evt);
            }
        });
        jreport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jreportActionPerformed(evt);
            }
        });

        jusermanagement.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jusermanagement.setText("USER MANAGEMENT");
        jusermanagement.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 2, true));
        jusermanagement.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jusermanagementComponentShown(evt);
            }
        });
        jusermanagement.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jusermanagementActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jreport, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jbills, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jmetereading, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jcustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(jlogout, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jusermanagement, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(64, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jcustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jmetereading, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jbills, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jreport, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jusermanagement, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jlogout, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(474, Short.MAX_VALUE))
        );

        jTabbedPane1.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPane1.setOpaque(true);

        jcustomerpanel.setBackground(new java.awt.Color(204, 204, 204));

        jaddcustomer.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jaddcustomer.setText("Add Customer");
        jaddcustomer.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jaddcustomer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jaddcustomerActionPerformed(evt);
            }
        });

        jedit.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jedit.setText("Edit");
        jedit.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jedit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jeditActionPerformed(evt);
            }
        });

        jdelete.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jdelete.setText("Delete");
        jdelete.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jdelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jdeleteActionPerformed(evt);
            }
        });

        jsearchbutton.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jsearchbutton.setText("🔍Search");
        jsearchbutton.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jsearchbutton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jsearchbuttonActionPerformed(evt);
            }
        });

        jcustomerTable.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jcustomerTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "customer_ID", "account_Number", "full_name", "Address", "contact_number", "email_address", "registration_date"
            }
        ));
        jcustomerTable.setRowHeight(40);
        jScrollPane1.setViewportView(jcustomerTable);

        javax.swing.GroupLayout jcustomerpanelLayout = new javax.swing.GroupLayout(jcustomerpanel);
        jcustomerpanel.setLayout(jcustomerpanelLayout);
        jcustomerpanelLayout.setHorizontalGroup(
            jcustomerpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jcustomerpanelLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jcustomerpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jaddcustomer, javax.swing.GroupLayout.DEFAULT_SIZE, 132, Short.MAX_VALUE)
                    .addComponent(jedit, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jdelete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jsearchbutton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 721, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(130, Short.MAX_VALUE))
        );
        jcustomerpanelLayout.setVerticalGroup(
            jcustomerpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jcustomerpanelLayout.createSequentialGroup()
                .addGroup(jcustomerpanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jcustomerpanelLayout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addComponent(jaddcustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jedit, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jdelete, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jsearchbutton, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jcustomerpanelLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(241, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jcustomerpanel);

        jPanel3.setBackground(new java.awt.Color(204, 204, 204));

        jmeterreadingtable.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jmeterreadingtable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "reading_id", "customer_id", "reading_date", "previous_reading", "current_reading", "consumption", "recorded_by	"
            }
        ));
        jmeterreadingtable.setPreferredSize(new java.awt.Dimension(525, 39960));
        jmeterreadingtable.setRowHeight(40);
        jScrollPane2.setViewportView(jmeterreadingtable);

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel3.setText("Meter Readings");
        jLabel3.setToolTipText("");
        jLabel3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jLabel3.setOpaque(true);

        jaddbutton2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jaddbutton2.setText("Add MR");
        jaddbutton2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jaddbutton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jaddbutton2ActionPerformed(evt);
            }
        });

        jeditbutton2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jeditbutton2.setText("Edit");
        jeditbutton2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jeditbutton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jeditbutton2ActionPerformed(evt);
            }
        });

        jsearchbutton2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jsearchbutton2.setText("Search");
        jsearchbutton2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jsearchbutton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jsearchbutton2ActionPerformed(evt);
            }
        });

        jdeletebutton2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jdeletebutton2.setText("Delete");
        jdeletebutton2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jdeletebutton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jdeletebutton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jaddbutton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jeditbutton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jdeletebutton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jsearchbutton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 777, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(58, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(56, 56, 56)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jaddbutton2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jeditbutton2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jdeletebutton2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jsearchbutton2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(244, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel3);

        jPanel4.setBackground(new java.awt.Color(204, 204, 204));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("BILLS");
        jLabel4.setOpaque(true);

        jgeneratebills.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jgeneratebills.setText("Generate bills");
        jgeneratebills.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jgeneratebills.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jgeneratebillsActionPerformed(evt);
            }
        });

        jeditbills.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jeditbills.setText("Edit Bills");
        jeditbills.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jeditbills.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jeditbillsActionPerformed(evt);
            }
        });

        jsearchbills.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jsearchbills.setText("Search");
        jsearchbills.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jsearchbills.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jsearchbillsActionPerformed(evt);
            }
        });

        jbillsTable.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jbillsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "bill_id", "customer_id", "reading_id", "bill_date", "due_date", "total_amount", "status", "generated_by"
            }
        ));
        jbillsTable.setRowHeight(40);
        jScrollPane4.setViewportView(jbillsTable);

        jprintbills.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jprintbills.setText("PrintBills");
        jprintbills.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jprintbills.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jprintbillsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jgeneratebills)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jeditbills, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jprintbills, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jsearchbills, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 779, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(216, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jgeneratebills, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jeditbills, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jsearchbills, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jprintbills, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(251, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel4);

        jPanel5.setBackground(new java.awt.Color(204, 204, 204));

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel5.setText("REPORTS");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(923, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 800, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("", jPanel5);

        jPanel6.setBackground(new java.awt.Color(204, 204, 204));

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel6.setText("User management");

        jusermanagementtable.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jusermanagementtable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "user_id", "username", "password", "full_name", "email_address", "contact_number", "role", "status"
            }
        ));
        jusermanagementtable.setRowHeight(40);
        jScrollPane3.setViewportView(jusermanagementtable);

        jaddaccount.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jaddaccount.setText("Add Account");
        jaddaccount.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jaddaccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jaddaccountActionPerformed(evt);
            }
        });

        jeditaccount.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jeditaccount.setText("Edit Account");
        jeditaccount.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jeditaccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jeditaccountActionPerformed(evt);
            }
        });

        jsearchaccount.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jsearchaccount.setText("Search Account");
        jsearchaccount.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jsearchaccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jsearchaccountActionPerformed(evt);
            }
        });

        jdeleteaccount.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jdeleteaccount.setText("Delete Account");
        jdeleteaccount.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jdeleteaccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jdeleteaccountActionPerformed(evt);
            }
        });

        jstatus.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jstatus.setText("Status");
        jstatus.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jstatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jstatusActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jaddaccount, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jeditaccount, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jsearchaccount, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jdeleteaccount, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jstatus, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(203, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 813, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 38, Short.MAX_VALUE)
                    .addComponent(jaddaccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jeditaccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jsearchaccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jdeleteaccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jstatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 590, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(212, 212, 212))
        );

        jTabbedPane1.addTab("", jPanel6);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 1007, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // ============================
    // BUTTONS
    // ============================
    private void jlogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jlogoutActionPerformed
        // TODO add your handling code here:
        int a = JOptionPane.showConfirmDialog(null, "Do you want to log out?", "SELECT", JOptionPane.YES_NO_OPTION);
        if (a == JOptionPane.YES_OPTION) {
            setVisible(false);
            new Hydro().setVisible(true);
        }
    }//GEN-LAST:event_jlogoutActionPerformed

    private void jlogoutComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jlogoutComponentShown
        // TODO add your handling code here:
    }//GEN-LAST:event_jlogoutComponentShown

    private void jusermanagementActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jusermanagementActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(4);
    }//GEN-LAST:event_jusermanagementActionPerformed

    private void jusermanagementComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jusermanagementComponentShown
        // TODO add your handling code here:
    }//GEN-LAST:event_jusermanagementComponentShown

    private void jreportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jreportActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(3);
    }//GEN-LAST:event_jreportActionPerformed

    private void jreportComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jreportComponentShown
        // TODO add your handling code here:
        
    }//GEN-LAST:event_jreportComponentShown

    private void jbillsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jbillsActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(2);
    }//GEN-LAST:event_jbillsActionPerformed

    private void jbillsComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jbillsComponentShown
        // TODO add your handling code here:
    }//GEN-LAST:event_jbillsComponentShown

    private void jmetereadingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jmetereadingActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(1);
        loadMeterReadingTable();
    }//GEN-LAST:event_jmetereadingActionPerformed

    private void jmetereadingComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jmetereadingComponentShown
        // TODO add your handling code here:

    }//GEN-LAST:event_jmetereadingComponentShown

    private void jcustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jcustomerActionPerformed
        // TODO add your handling code here:
        jTabbedPane1.setSelectedIndex(0);

    }//GEN-LAST:event_jcustomerActionPerformed

    private void jcustomerComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jcustomerComponentShown
        // TODO add your handling code here:
    }//GEN-LAST:event_jcustomerComponentShown

    private void jeditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jeditActionPerformed
        // TODO add your handling code here:
        String selectedCustomerId = "CUST001";
        showCustomerDialog("Edit", selectedCustomerId);
    }//GEN-LAST:event_jeditActionPerformed

    private void jdeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jdeleteActionPerformed
        // TODO add your handling code here:
    String fullName = JOptionPane.showInputDialog(this, "Enter the full name of the customer to delete:", "Delete Customer", JOptionPane.WARNING_MESSAGE);

    if (fullName == null || fullName.trim().isEmpty()) {
        return; // user canceled or entered nothing
    }

    int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete customer \"" + fullName + "\" and their user account?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        // Delete from users table first
        String sqlDeleteUser = "DELETE FROM users WHERE full_name = ?";
        PreparedStatement psUser = conn.prepareStatement(sqlDeleteUser);
        psUser.setString(1, fullName.trim());
        psUser.executeUpdate();

        // Delete from customers table
        String sqlDeleteCustomer = "DELETE FROM customers WHERE full_name = ?";
        PreparedStatement psCustomer = conn.prepareStatement(sqlDeleteCustomer);
        psCustomer.setString(1, fullName.trim());
        psCustomer.executeUpdate();

        JOptionPane.showMessageDialog(this, "Customer and linked user account deleted successfully!");
        loadCustomerTable(); // Refresh table

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }

        
    }//GEN-LAST:event_jdeleteActionPerformed

    private void jaddcustomerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jaddcustomerActionPerformed
        // TODO add your handling code here:
        showCustomerDialog("Add", null);
    }//GEN-LAST:event_jaddcustomerActionPerformed

    private void jsearchbuttonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jsearchbuttonActionPerformed
        // TODO add your handling code here:
    String fullName = JOptionPane.showInputDialog(this, "Enter the full name of the customer to search:", "Search Customer", JOptionPane.QUESTION_MESSAGE);

    if (fullName == null) return; // user canceled
    fullName = fullName.trim();

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("Customer ID");
    model.addColumn("Account Number");
    model.addColumn("Full Name");
    model.addColumn("Email Address");
    model.addColumn("Address");
    model.addColumn("Contact Number");

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        String sql;
        PreparedStatement ps;

        if (fullName.isEmpty()) {
            // If input is empty, show all customers
            sql = "SELECT * FROM customers";
            ps = conn.prepareStatement(sql);
        } else {
            sql = "SELECT * FROM customers WHERE full_name LIKE ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + fullName + "%"); // partial match
        }

        ResultSet rs = ps.executeQuery();
        boolean found = false;

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("customer_id"),
                rs.getString("account_number"),
                rs.getString("full_name"),
                rs.getString("email_address"),
                rs.getString("address"),
                rs.getString("contact_number")
            });
            found = true;
        }

        if (!found && !fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No customer found with that name.");
        }

        jcustomerTable.setModel(model);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
    }//GEN-LAST:event_jsearchbuttonActionPerformed

    private void jaddbutton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jaddbutton2ActionPerformed
        // TODO add your handling code here:
        showMeterReadingDialog("Add", null);
    }//GEN-LAST:event_jaddbutton2ActionPerformed

    private void jeditbutton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jeditbutton2ActionPerformed
        // TODO add your handling code here:
 JTextField usernameField = new JTextField();
    JTextField passwordField = new JTextField();
    JTextField fullNameField = new JTextField();
    JTextField emailField = new JTextField();
    JTextField contactField = new JTextField();
    JTextField roleField = new JTextField();

    Object[] fields = {
        "Username:", usernameField,
        "Password:", passwordField,
        "Full Name:", fullNameField,
        "Email Address:", emailField,
        "Contact Number:", contactField,
        "Role:", roleField
    };

    int option = JOptionPane.showConfirmDialog(null, fields, "Add New Account", JOptionPane.OK_CANCEL_OPTION);

    if (option == JOptionPane.OK_OPTION) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String contact = contactField.getText().trim();
        String role = roleField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Username, Password, and Full Name are required!");
            return;
        }

        try (Connection conn = DatabaseConnection.connectDB()) {
            String sql = "INSERT INTO users (username, password, full_name, email_address, contact_number, role, status) "
                       + "VALUES (?, ?, ?, ?, ?, ?, 'Active')";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, fullName);
            pst.setString(4, email);
            pst.setString(5, contact);
            pst.setString(6, role);

            int rowsInserted = pst.executeUpdate();
            if (rowsInserted > 0) {
                JOptionPane.showMessageDialog(null, "✅ Account added successfully!");
                loadUserManagementTable(); // refresh table after insert
            } else {
                JOptionPane.showMessageDialog(null, "⚠️ Failed to add account.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "❌ Database Error: " + e.getMessage());
        }
    }
    }//GEN-LAST:event_jeditbutton2ActionPerformed

    private void jdeletebutton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jdeletebutton2ActionPerformed
        // TODO add your handling code here:
            int selectedRow = jmeterreadingtable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Select a meter reading to delete.");
        return;
    }

    int readingId = Integer.parseInt(jmeterreadingtable.getValueAt(selectedRow, 0).toString());
    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this meter reading?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        String sql = "DELETE FROM meter_reading WHERE reading_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, readingId);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Meter reading deleted successfully!");
        loadMeterReadingTable();

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
    }//GEN-LAST:event_jdeletebutton2ActionPerformed

    private void jsearchbutton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jsearchbutton2ActionPerformed
        // TODO add your handling code here:
            String searchName = JOptionPane.showInputDialog(this, "Enter customer name to search:", "Search Meter Reading", JOptionPane.QUESTION_MESSAGE);
    if (searchName == null) return;
    searchName = searchName.trim();

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("Reading ID");
    model.addColumn("Customer ID");
    model.addColumn("Customer Name");
    model.addColumn("Reading Date");
    model.addColumn("Previous Reading");
    model.addColumn("Current Reading");
    model.addColumn("Consumption");
    model.addColumn("Recorded By");

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        String sql = "SELECT mr.reading_id, mr.customer_id, c.full_name AS customer_name, " +
                     "mr.reading_date, mr.previous_reading, mr.current_reading, mr.consumption, " +
                     "u.full_name AS recorder_name " +
                     "FROM meter_reading mr " +
                     "LEFT JOIN customers c ON mr.customer_id = c.customer_id " +
                     "LEFT JOIN users u ON mr.recorded_by = u.user_id " +
                     (searchName.isEmpty() ? "" : "WHERE c.full_name LIKE ? ") +
                     "ORDER BY mr.reading_id DESC";

        PreparedStatement ps = conn.prepareStatement(sql);
        if (!searchName.isEmpty()) ps.setString(1, "%" + searchName + "%");
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("reading_id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name") != null ? rs.getString("customer_name") : "Unknown",
                rs.getDate("reading_date"),
                rs.getDouble("previous_reading"),
                rs.getDouble("current_reading"),
                rs.getDouble("consumption"),
                rs.getString("recorder_name") != null ? rs.getString("recorder_name") : "Unknown"
            });
        }

        jmeterreadingtable.setModel(model);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
    }//GEN-LAST:event_jsearchbutton2ActionPerformed

    private void jgeneratebillsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jgeneratebillsActionPerformed
        // TODO add your handling code here:
            int confirm = JOptionPane.showConfirmDialog(this, 
        "Do you want to generate bills for all meter readings?", 
        "Generate Bills", 
        JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) return;

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        // Get all meter readings that do not yet have a bill
        String sql = "SELECT mr.reading_id, mr.customer_id, mr.consumption " +
                     "FROM meter_reading mr " +
                     "LEFT JOIN bills b ON mr.reading_id = b.reading_id " +
                     "WHERE b.reading_id IS NULL";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            int readingId = rs.getInt("reading_id");
            int customerId = rs.getInt("customer_id");
            double consumption = rs.getDouble("consumption");
            double ratePerUnit = 15.0; // Example rate, adjust if needed
            double totalAmount = consumption * ratePerUnit;

            // Insert into bills table
            String insertSql = "INSERT INTO bills (customer_id, reading_id, bill_date, due_date, total_amount, status, generated_by) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement psInsert = conn.prepareStatement(insertSql);
            psInsert.setInt(1, customerId);
            psInsert.setInt(2, readingId);
            psInsert.setDate(3, new java.sql.Date(System.currentTimeMillis()));
            psInsert.setDate(4, java.sql.Date.valueOf(java.time.LocalDate.now().plusDays(15))); // due date after 15 days
            psInsert.setDouble(5, totalAmount);
            psInsert.setString(6, "Pending");
            psInsert.setInt(7, getLoggedUserId());
            psInsert.executeUpdate();
        }

        JOptionPane.showMessageDialog(this, "Bills generated successfully!");
        loadBillsTable();

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
        
    }//GEN-LAST:event_jgeneratebillsActionPerformed

    private void jeditbillsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jeditbillsActionPerformed
        // TODO add your handling code here:
        int selectedRow = jbillsTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Select a bill to edit first.");
        return;
    }

    int billId = Integer.parseInt(jbillsTable.getValueAt(selectedRow, 0).toString());

    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) return;

        String sql = "SELECT * FROM bills WHERE bill_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, billId);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) return;

        // Show edit dialog
        JDialog dialog = new JDialog(this, "Edit Bill", true);
        dialog.setSize(400, 300);
        dialog.setLayout(new GridLayout(6, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JLabel lblTotal = new JLabel("Total Amount:");
        JTextField txtTotal = new JTextField(String.valueOf(rs.getDouble("total_amount")));

        JLabel lblStatus = new JLabel("Status:");
        String[] statuses = {"Pending", "Paid", "Overdue"};
        JComboBox<String> cmbStatus = new JComboBox<>(statuses);
        cmbStatus.setSelectedItem(rs.getString("status"));

        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");

        btnSave.addActionListener(e -> {
            try {
                double totalAmount = Double.parseDouble(txtTotal.getText().trim());
                String status = cmbStatus.getSelectedItem().toString();

                String updateSql = "UPDATE bills SET total_amount=?, status=? WHERE bill_id=?";
                PreparedStatement psUpdate = conn.prepareStatement(updateSql);
                psUpdate.setDouble(1, totalAmount);
                psUpdate.setString(2, status);
                psUpdate.setInt(3, billId);
                psUpdate.executeUpdate();

                JOptionPane.showMessageDialog(dialog, "Bill updated successfully!");
                loadBillsTable();
                dialog.dispose();

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "SQL Error: " + ex.getMessage());
            }
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        dialog.add(lblTotal); dialog.add(txtTotal);
        dialog.add(lblStatus); dialog.add(cmbStatus);
        dialog.add(new JLabel()); dialog.add(new JLabel());
        dialog.add(btnSave); dialog.add(btnCancel);

        dialog.setVisible(true);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
    }//GEN-LAST:event_jeditbillsActionPerformed

    private void jsearchbillsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jsearchbillsActionPerformed
        // TODO add your handling code here:
            String searchInput = JOptionPane.showInputDialog(this, "Enter customer ID or bill status to search:", "Search Bills", JOptionPane.QUESTION_MESSAGE);
    if (searchInput == null) return;
    searchInput = searchInput.trim();

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("Bill ID");
    model.addColumn("Customer ID");
    model.addColumn("Reading ID");
    model.addColumn("Bill Date");
    model.addColumn("Due Date");
    model.addColumn("Total Amount");
    model.addColumn("Status");
    model.addColumn("Generated By");

    try (Connection conn = DatabaseConnection.connectDB()) {
        String sql = "SELECT b.bill_id, b.customer_id, b.reading_id, b.bill_date, b.due_date, b.total_amount, b.status, u.username AS generated_by " +
                     "FROM bills b LEFT JOIN users u ON b.generated_by = u.user_id " +
                     "WHERE b.customer_id LIKE ? OR b.status LIKE ? ORDER BY b.bill_id DESC";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "%" + searchInput + "%");
        ps.setString(2, "%" + searchInput + "%");

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("bill_id"),
                rs.getInt("customer_id"),
                rs.getInt("reading_id"),
                rs.getDate("bill_date"),
                rs.getDate("due_date"),
                rs.getDouble("total_amount"),
                rs.getString("status"),
                rs.getString("generated_by")
            });
        }

        jbillsTable.setModel(model);

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
    }
    }//GEN-LAST:event_jsearchbillsActionPerformed

    private void jprintbillsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jprintbillsActionPerformed
    String customerName = JOptionPane.showInputDialog(this, 
        "Enter customer name to display bills (leave empty for all bills):", 
        "Print Bills", JOptionPane.QUESTION_MESSAGE);
    
    if (customerName == null) return; // user cancelled
    customerName = customerName.trim();

    // Create dialog
    JDialog dialog = new JDialog(this, "Bills Preview", true);
    dialog.setSize(700, 400);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(new BorderLayout());

    // Table for bills
    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("Bill ID");
    model.addColumn("Customer ID");
    model.addColumn("Customer Name");
    model.addColumn("Account Number");
    model.addColumn("Service Address");
    model.addColumn("Bill Date");
    model.addColumn("Due Date");
    model.addColumn("Total Amount");

    JTable table = new JTable(model);
    JScrollPane scroll = new JScrollPane(table);
    dialog.add(scroll, BorderLayout.CENTER);

    // Load bills
    try (Connection conn = DatabaseConnection.connectDB()) {
        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed.");
            return;
        }

        String sql = "SELECT b.bill_id, b.customer_id, c.full_name AS customer_name, " +
                     "c.account_number, c.address AS service_address, b.bill_date, b.due_date, b.total_amount " +
                     "FROM bills b " +
                     "LEFT JOIN customers c ON b.customer_id = c.customer_id ";
        if (!customerName.isEmpty()) sql += "WHERE c.full_name LIKE ? ";
        sql += "ORDER BY b.bill_id ASC";

        PreparedStatement ps = conn.prepareStatement(sql);
        if (!customerName.isEmpty()) ps.setString(1, "%" + customerName + "%");
        ResultSet rs = ps.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            model.addRow(new Object[]{
                rs.getInt("bill_id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("account_number"),
                rs.getString("service_address"),
                rs.getString("bill_date"),
                rs.getString("due_date"),
                rs.getDouble("total_amount")
            });
        }

        if (!found) {
            JOptionPane.showMessageDialog(this, "No bills found for the specified customer.");
            dialog.dispose();
            return;
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "SQL Error: " + e.getMessage());
        dialog.dispose();
        return;
    }

    // Print button
    JButton printBtn = new JButton("Print Bills");
    printBtn.addActionListener(ae -> {
        try {
            StringBuilder printData = new StringBuilder();
            for (int i = 0; i < model.getRowCount(); i++) {
                printData.append("======================================\n");
                printData.append("            PAYMENT STUB\n              ");
                printData.append("Contract Acct No.: ").append(model.getValueAt(i, 3)).append("\n");
                printData.append("Account Name: ").append(model.getValueAt(i, 2)).append("\n");
                printData.append("Service Address: ").append(model.getValueAt(i, 4)).append("\n");
                printData.append("Bill Date: ").append(model.getValueAt(i, 5)).append("\n");
                printData.append("Total Amount Due: PHP ").append(model.getValueAt(i, 7)).append("\n");
                printData.append("Due Date: ").append(model.getValueAt(i, 6)).append("\n");
                printData.append("======================================\n\n");
            }
            JTextArea textArea = new JTextArea(printData.toString());
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            textArea.setEditable(false);
            boolean done = textArea.print();
            if (done) JOptionPane.showMessageDialog(dialog, "Bills printed successfully!");
            else JOptionPane.showMessageDialog(dialog, "Printing cancelled.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(dialog, "Error printing bills: " + ex.getMessage());
        }
    });

    JPanel bottomPanel = new JPanel();
    bottomPanel.add(printBtn);
    dialog.add(bottomPanel, BorderLayout.SOUTH);

    dialog.setVisible(true);
    }//GEN-LAST:event_jprintbillsActionPerformed

    private void jaddaccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jaddaccountActionPerformed
        // TODO add your handling code here:
    JTextField txtUsername = new JTextField();
    JPasswordField txtPassword = new JPasswordField();
    JTextField txtFullName = new JTextField();
    JTextField txtEmail = new JTextField();
    JTextField txtContact = new JTextField();
    String[] roles = {"Customer", "BillingStaff", "HeadAdmin"}; // ✅ fixed roles
    JComboBox<String> cbRole = new JComboBox<>(roles);
    JCheckBox chkShowPassword = new JCheckBox("Show Password");

    Object[] message = {
        "Full Name:", txtFullName,
        "Username:", txtUsername,
        "Password:", txtPassword,
        "", chkShowPassword, // show password checkbox
        "Email Address:", txtEmail,
        "Contact Number:", txtContact,
        "Role:", cbRole
    };

    // Show password toggle
    chkShowPassword.addActionListener(e -> txtPassword.setEchoChar(
        chkShowPassword.isSelected() ? (char)0 : '•'
    ));

    int option = JOptionPane.showConfirmDialog(this, message, "Add User Account", JOptionPane.OK_CANCEL_OPTION);
    if (option == JOptionPane.OK_OPTION) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String contact = txtContact.getText().trim();
        String role = cbRole.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return;
        }

        try (Connection conn = DatabaseConnection.connectDB()) {
            if (conn == null) { JOptionPane.showMessageDialog(this, "Database connection failed."); return; }

            String sql = "INSERT INTO users (full_name, username, password, email_address, contact_number, role, status) VALUES (?, ?, ?, ?, ?, ?, 'Active')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, email);
            ps.setString(5, contact);
            ps.setString(6, role);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "User account added successfully!");
            loadUserManagementTable(); // reload the table
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage());
        }
    }
    }//GEN-LAST:event_jaddaccountActionPerformed

    private void jeditaccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jeditaccountActionPerformed
        // TODO add your handling code here:
    String fullName = JOptionPane.showInputDialog("Enter Full Name to Edit:");
    if (fullName == null || fullName.trim().isEmpty()) return;

    try (Connection conn = DatabaseConnection.connectDB()) {
        String sql = "SELECT * FROM users WHERE full_name = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, fullName);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            JTextField usernameField = new JTextField(rs.getString("username"));
            JTextField passwordField = new JTextField(rs.getString("password"));
            JTextField fullNameField = new JTextField(rs.getString("full_name"));
            JTextField emailField = new JTextField(rs.getString("email_address"));
            JTextField contactField = new JTextField(rs.getString("contact_number"));
            JTextField roleField = new JTextField(rs.getString("role"));

            Object[] fields = {
                "Username:", usernameField,
                "Password:", passwordField,
                "Full Name:", fullNameField,
                "Email Address:", emailField,
                "Contact Number:", contactField,
                "Role:", roleField
            };

            int option = JOptionPane.showConfirmDialog(null, fields, "Edit Account", JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                String update = "UPDATE users SET username=?, password=?, full_name=?, email_address=?, contact_number=?, role=? WHERE user_id=?";
                PreparedStatement updatePst = conn.prepareStatement(update);
                updatePst.setString(1, usernameField.getText());
                updatePst.setString(2, passwordField.getText());
                updatePst.setString(3, fullNameField.getText());
                updatePst.setString(4, emailField.getText());
                updatePst.setString(5, contactField.getText());
                updatePst.setString(6, roleField.getText());
                updatePst.setInt(7, rs.getInt("user_id"));
                updatePst.executeUpdate();

                JOptionPane.showMessageDialog(null, "✅ Account updated successfully!");
                loadUserManagementTable();
            }
        } else {
            JOptionPane.showMessageDialog(null, "⚠️ User not found!");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "❌ Error editing user: " + e.getMessage());
    }
    }//GEN-LAST:event_jeditaccountActionPerformed

    private void jsearchaccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jsearchaccountActionPerformed
        // TODO add your handling code here:
       String keyword = JOptionPane.showInputDialog(this, "Enter username or full name to search:");

    if (keyword == null || keyword.trim().isEmpty()) {
        return; // user cancelled or left it blank
    }

    DefaultTableModel model = new DefaultTableModel(
        new String[]{"User ID", "Username", "Password", "Full Name", "Email Address", "Contact Number", "Role", "Status"},
        0
    );

    try (Connection conn = DatabaseConnection.connectDB();
         PreparedStatement pst = conn.prepareStatement(
             "SELECT user_id, username, password, full_name, email_address, contact_number, role, status " +
             "FROM users WHERE username LIKE ? OR full_name LIKE ?")) {

        String search = "%" + keyword.trim() + "%";
        pst.setString(1, search);
        pst.setString(2, search);

        ResultSet rs = pst.executeQuery();

        boolean found = false;
        while (rs.next()) {
            found = true;
            model.addRow(new Object[]{
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("full_name"),
                rs.getString("email_address"),
                rs.getString("contact_number"),
                rs.getString("role"),
                rs.getString("status")
            });
        }

        jusermanagementtable.setModel(model);

        if (!found) {
            JOptionPane.showMessageDialog(this, "⚠️ No matching users found for \"" + keyword + "\"");
        } else {
            JOptionPane.showMessageDialog(this, "✅ Search completed successfully!");
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "❌ Error searching users: " + e.getMessage());
    }
    }//GEN-LAST:event_jsearchaccountActionPerformed

    private void jdeleteaccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jdeleteaccountActionPerformed
        // TODO add your handling code here:
       int row = jusermanagementtable.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Please select a user to delete.");
        return;
    }

    int userId = (int) jusermanagementtable.getValueAt(row, 0);
    int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this user?", "Confirm", JOptionPane.YES_NO_OPTION);
    if (confirm == JOptionPane.YES_OPTION) {
        UserManagement.deleteUser(userId, jusermanagementtable);
    }
    }//GEN-LAST:event_jdeleteaccountActionPerformed

    private void jstatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jstatusActionPerformed
        // TODO add your handling code here:
 int row = jusermanagementtable.getSelectedRow();
       String fullName = JOptionPane.showInputDialog("Enter Full Name to Change Status:");
    if (fullName == null || fullName.trim().isEmpty()) return;

    try (Connection conn = DatabaseConnection.connectDB()) {
        String checkSql = "SELECT * FROM users WHERE full_name = ?";
        PreparedStatement pst = conn.prepareStatement(checkSql);
        pst.setString(1, fullName);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            String currentStatus = rs.getString("status");
            String[] options = {"Active", "Inactive"};
            String newStatus = (String) JOptionPane.showInputDialog(null, 
                "Current Status: " + currentStatus + "\nChoose new status:",
                "Change Account Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                currentStatus);

            if (newStatus != null && !newStatus.equals(currentStatus)) {
                String updateSql = "UPDATE users SET status = ? WHERE full_name = ?";
                PreparedStatement updatePst = conn.prepareStatement(updateSql);
                updatePst.setString(1, newStatus);
                updatePst.setString(2, fullName);
                updatePst.executeUpdate();

                JOptionPane.showMessageDialog(null, "✅ Status updated to " + newStatus);
                loadUserManagementTable();
            }
        } else {
            JOptionPane.showMessageDialog(null, "⚠️ User not found!");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "❌ Error updating status: " + e.getMessage());
    }
    }//GEN-LAST:event_jstatusActionPerformed

    

    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JButton jaddaccount;
    private javax.swing.JButton jaddbutton2;
    private javax.swing.JButton jaddcustomer;
    private javax.swing.JButton jbills;
    private javax.swing.JTable jbillsTable;
    private javax.swing.JButton jcustomer;
    private javax.swing.JTable jcustomerTable;
    private javax.swing.JPanel jcustomerpanel;
    private javax.swing.JButton jdelete;
    private javax.swing.JButton jdeleteaccount;
    private javax.swing.JButton jdeletebutton2;
    private javax.swing.JButton jedit;
    private javax.swing.JButton jeditaccount;
    private javax.swing.JButton jeditbills;
    private javax.swing.JButton jeditbutton2;
    private javax.swing.JButton jgeneratebills;
    private javax.swing.JButton jlogout;
    private javax.swing.JButton jmetereading;
    private javax.swing.JTable jmeterreadingtable;
    private javax.swing.JButton jprintbills;
    private javax.swing.JButton jreport;
    private javax.swing.JButton jsearchaccount;
    private javax.swing.JButton jsearchbills;
    private javax.swing.JButton jsearchbutton;
    private javax.swing.JButton jsearchbutton2;
    private javax.swing.JButton jstatus;
    private javax.swing.JButton jusermanagement;
    private javax.swing.JTable jusermanagementtable;
    // End of variables declaration//GEN-END:variables
}
