import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class PayrollFrame extends JFrame {

    // Variables to keep minimum values (so we don't reduce salaries)
    private float minBaseAdmin = 1000f;
    private float minBaseTeach = 1200f;
    private float minBonRes = 300f;
    private float minBonLib = 150f;

    public PayrollFrame() {
        super("System Misthodosias UoC (HY360)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 750);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Hire tab
        JPanel adminPanel = new JPanel(new GridLayout(1, 2));
        // Panel for Hiring
        JPanel hirePanel = new JPanel(new GridLayout(13, 2));
        hirePanel.setBorder(BorderFactory.createTitledBorder("Hire Employee"));
        JTextField txtEid = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtSurname = new JTextField();
        JTextField txtAddress = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtIban = new JTextField();
        JTextField txtBank = new JTextField();
        JTextField txtDate = new JTextField("2026-02-01");
        JCheckBox chkMarried = new JCheckBox("Married");
        JComboBox<String> cmbCat = new JComboBox<>(new String[]{"ADMIN", "TEACHING"});
        JComboBox<String> cmbType = new JComboBox<>(new String[]{"PERMANENT", "CONTRACT"});
        JTextField txtDid = new JTextField();
        JButton btnHire = new JButton("Hire");

        hirePanel.add(new JLabel("ID:")); hirePanel.add(txtEid);
        hirePanel.add(new JLabel("Name:")); hirePanel.add(txtName);
        hirePanel.add(new JLabel("Surname:")); hirePanel.add(txtSurname);
        hirePanel.add(new JLabel("Address:")); hirePanel.add(txtAddress);
        hirePanel.add(new JLabel("Phone:")); hirePanel.add(txtPhone);
        hirePanel.add(new JLabel("IBAN:")); hirePanel.add(txtIban);
        hirePanel.add(new JLabel("Bank:")); hirePanel.add(txtBank);
        hirePanel.add(new JLabel("Date:")); hirePanel.add(txtDate);
        hirePanel.add(new JLabel("Status:")); hirePanel.add(chkMarried);
        hirePanel.add(new JLabel("Cat:")); hirePanel.add(cmbCat);
        hirePanel.add(new JLabel("Type:")); hirePanel.add(cmbType);
        hirePanel.add(new JLabel("Dept ID:")); hirePanel.add(txtDid);
        hirePanel.add(new JLabel("")); hirePanel.add(btnHire);

        // Right side: depts and contracts
        JPanel rightAdmin = new JPanel(new GridLayout(2, 1));
        // Add Dept
        JPanel deptPanel = new JPanel(new GridLayout(3, 2));
        deptPanel.setBorder(BorderFactory.createTitledBorder("Create Department"));
        JTextField txtDeptName = new JTextField();
        JButton btnAddDept = new JButton("Add Dept");
        deptPanel.add(new JLabel("Name:")); deptPanel.add(txtDeptName);
        deptPanel.add(new JLabel("")); deptPanel.add(btnAddDept);
        deptPanel.add(new JLabel("")); deptPanel.add(new JLabel(""));
        // Sign Contract
        JPanel contractPanel = new JPanel(new GridLayout(5, 2));
        contractPanel.setBorder(BorderFactory.createTitledBorder("Sign Contract"));
        JTextField txtCId = new JTextField();
        JTextField txtCStart = new JTextField("2026-02-01");
        JTextField txtCEnd = new JTextField("2026-08-31");
        JTextField txtCSal = new JTextField();
        JButton btnContr = new JButton("Sign");
        contractPanel.add(new JLabel("ID:")); contractPanel.add(txtCId);
        contractPanel.add(new JLabel("Start:")); contractPanel.add(txtCStart);
        contractPanel.add(new JLabel("End:")); contractPanel.add(txtCEnd);
        contractPanel.add(new JLabel("Salary:")); contractPanel.add(txtCSal);
        contractPanel.add(new JLabel("")); contractPanel.add(btnContr);

        rightAdmin.add(deptPanel);
        rightAdmin.add(contractPanel);

        adminPanel.add(hirePanel);
        adminPanel.add(rightAdmin);

        // Button actions for Admin
        btnAddDept.addActionListener(e -> {
            try { DatabaseHelper.addDepartment(txtDeptName.getText()); JOptionPane.showMessageDialog(this, "Department Added!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnHire.addActionListener(e -> {
            try {
                DatabaseHelper.hireEmployee(Integer.parseInt(txtEid.getText()), txtName.getText(), txtSurname.getText(),
                        txtAddress.getText(), txtPhone.getText(), txtIban.getText(), txtBank.getText(),
                        LocalDate.parse(txtDate.getText()), chkMarried.isSelected(),
                        (String) cmbCat.getSelectedItem(), (String) cmbType.getSelectedItem(),
                        Integer.parseInt(txtDid.getText()));
                JOptionPane.showMessageDialog(this, "Hired!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnContr.addActionListener(e -> {
            try { DatabaseHelper.signContract(Integer.parseInt(txtCId.getText()), LocalDate.parse(txtCStart.getText()), LocalDate.parse(txtCEnd.getText()), Float.parseFloat(txtCSal.getText())); JOptionPane.showMessageDialog(this, "Signed!"); }
            catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        // Actions tab
        JPanel actionPanel = new JPanel(new GridLayout(1, 2));

        // Update Panel
        JPanel updatePanel = new JPanel(new GridLayout(6, 2));
        updatePanel.setBorder(BorderFactory.createTitledBorder("Update (Leave empty to keep old)"));
        JTextField txtUpdId = new JTextField();
        JTextField txtUpdAddr = new JTextField();
        JTextField txtUpdPhone = new JTextField();
        JTextField txtUpdIban = new JTextField();
        JCheckBox chkUpdStatus = new JCheckBox("Married (Check = Yes, Uncheck = No)");
        JButton btnUpdate = new JButton("Update");

        updatePanel.add(new JLabel("ID:")); updatePanel.add(txtUpdId);
        updatePanel.add(new JLabel("New Address:")); updatePanel.add(txtUpdAddr);
        updatePanel.add(new JLabel("New Phone:")); updatePanel.add(txtUpdPhone);
        updatePanel.add(new JLabel("New IBAN:")); updatePanel.add(txtUpdIban);
        updatePanel.add(new JLabel("New Status:")); updatePanel.add(chkUpdStatus);
        updatePanel.add(new JLabel("")); updatePanel.add(btnUpdate);

        JPanel rightActions = new JPanel(new GridLayout(2, 1));

        // Add kid Panel
        JPanel childPanel = new JPanel(new GridLayout(4, 2));
        childPanel.setBorder(BorderFactory.createTitledBorder("Add Child"));
        JTextField txtKidEid = new JTextField();
        JTextField txtKidBirth = new JTextField("2015-01-01");
        JButton btnAddKid = new JButton("Add Child");
        childPanel.add(new JLabel("Parent ID:")); childPanel.add(txtKidEid);
        childPanel.add(new JLabel("Birth Date:")); childPanel.add(txtKidBirth);
        childPanel.add(new JLabel("")); childPanel.add(btnAddKid);

        // Fire Panel
        JPanel firePanel = new JPanel(new GridLayout(4, 2));
        firePanel.setBorder(BorderFactory.createTitledBorder("Fire/Retire"));
        JTextField txtFireId = new JTextField();
        JTextField txtFireDate = new JTextField("2026-02-28");
        JButton btnFire = new JButton("Fire");
        firePanel.add(new JLabel("ID:")); firePanel.add(txtFireId);
        firePanel.add(new JLabel("Date:")); firePanel.add(txtFireDate);
        firePanel.add(new JLabel("Uses Payroll Vals:"));
        firePanel.add(btnFire);

        rightActions.add(childPanel);
        rightActions.add(firePanel);
        actionPanel.add(updatePanel);
        actionPanel.add(rightActions);

        // Button actions for Actions
        btnUpdate.addActionListener(e -> {
            try {
                DatabaseHelper.updateEmployeeDetails(Integer.parseInt(txtUpdId.getText()), txtUpdAddr.getText(), txtUpdPhone.getText(), txtUpdIban.getText(), chkUpdStatus.isSelected());
                JOptionPane.showMessageDialog(this, "Updated!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnAddKid.addActionListener(e -> {
            try {
                // Calls the logic (checks marriage inside)
                DatabaseHelper.addChild(Integer.parseInt(txtKidEid.getText()), LocalDate.parse(txtKidBirth.getText()));
                JOptionPane.showMessageDialog(this, "Child Added!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        btnFire.addActionListener(e -> {
            try {
                DatabaseHelper.fireOrRetireEmployee(Integer.parseInt(txtFireId.getText()), LocalDate.parse(txtFireDate.getText()), minBaseAdmin, minBaseTeach, minBonRes, minBonLib);
                JOptionPane.showMessageDialog(this, "Fired & Paid!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });

        // Payroll tab
        JPanel payrollPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        JTextField txtPayDate = new JTextField("2026-02-28");
        JTextField txtInAdmin = new JTextField(String.valueOf(minBaseAdmin));
        JTextField txtInTeach = new JTextField(String.valueOf(minBaseTeach));
        JTextField txtInRes = new JTextField(String.valueOf(minBonRes));
        JTextField txtInLib = new JTextField(String.valueOf(minBonLib));
        JButton btnRun = new JButton("EXECUTE PAYROLL");

        payrollPanel.add(new JLabel("Payment Date:")); payrollPanel.add(txtPayDate);
        payrollPanel.add(new JLabel("Base Admin:")); payrollPanel.add(txtInAdmin);
        payrollPanel.add(new JLabel("Base Teach:")); payrollPanel.add(txtInTeach);
        payrollPanel.add(new JLabel("Bonus Research:")); payrollPanel.add(txtInRes);
        payrollPanel.add(new JLabel("Bonus Lib:")); payrollPanel.add(txtInLib);
        payrollPanel.add(new JLabel("")); payrollPanel.add(btnRun);

        btnRun.addActionListener(e -> {
            try {
                float inAdmin = Float.parseFloat(txtInAdmin.getText());
                float inTeach = Float.parseFloat(txtInTeach.getText());
                float inRes = Float.parseFloat(txtInRes.getText());
                float inLib = Float.parseFloat(txtInLib.getText());

                // Can't add values smaller than the previous ones
                if (inAdmin < minBaseAdmin || inTeach < minBaseTeach || inRes < minBonRes || inLib < minBonLib) {
                    JOptionPane.showMessageDialog(this, "ERROR: Cannot reduce salaries/bonuses below previous values!", "Security Alert", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update the prevs
                minBaseAdmin = inAdmin; minBaseTeach = inTeach; minBonRes = inRes; minBonLib = inLib;

                DatabaseHelper.runPayroll(LocalDate.parse(txtPayDate.getText()), inAdmin, inTeach, inRes, inLib);
                JOptionPane.showMessageDialog(this, "Payroll Completed Successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        // Reports tab
        JPanel reportPanel = new JPanel(new BorderLayout());

        // Raw sql Panel
        JPanel rawPanel = new JPanel(new BorderLayout());
        rawPanel.setBorder(BorderFactory.createTitledBorder("Raw SQL Query"));
        JTextArea txtQuery = new JTextArea(4, 40);
        JButton btnExecQuery = new JButton("Execute SQL");
        rawPanel.add(new JScrollPane(txtQuery), BorderLayout.CENTER);
        rawPanel.add(btnExecQuery, BorderLayout.SOUTH);

        // Report buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout());
        buttonsPanel.setBorder(BorderFactory.createTitledBorder("Predefined Reports"));
        JTextField txtRepDate = new JTextField("2026-02-28", 10);
        JTextField txtRepID = new JTextField("1", 5);
        JButton q1 = new JButton("Q1: Status");
        JButton q2 = new JButton("Q2: Stats");
        JButton q3 = new JButton("Q3: Evolution");
        JButton q4 = new JButton("Q4: History");
        JButton q5 = new JButton("Q5: Cost");

        buttonsPanel.add(new JLabel("Date:")); buttonsPanel.add(txtRepDate);
        buttonsPanel.add(new JLabel("ID:")); buttonsPanel.add(txtRepID);
        buttonsPanel.add(q1); buttonsPanel.add(q2); buttonsPanel.add(q3); buttonsPanel.add(q4); buttonsPanel.add(q5);

        // Put them together
        JPanel topContainer = new JPanel(new GridLayout(2,1));
        topContainer.add(rawPanel);
        topContainer.add(buttonsPanel);
        reportPanel.add(topContainer, BorderLayout.NORTH);

        // Text area for results
        JTextArea txtResult = new JTextArea();
        txtResult.setFont(new Font("Monospaced", Font.PLAIN, 12));
        reportPanel.add(new JScrollPane(txtResult), BorderLayout.CENTER);

        // Button actions for Reports
        btnExecQuery.addActionListener(e -> {
            try {
                String result = DatabaseHelper.executeRawQuery(txtQuery.getText());
                // Show in popup window
                JTextArea resArea = new JTextArea(result);
                resArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JOptionPane.showMessageDialog(this, new JScrollPane(resArea), "Query Result", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage()); }
        });

        q1.addActionListener(e -> showRes(safeQ(() -> DatabaseHelper.getQuery1_PayrollStatus(LocalDate.parse(txtRepDate.getText())))));
        q2.addActionListener(e -> showRes(safeQ(() -> DatabaseHelper.getQuery2_SalaryStats(LocalDate.parse(txtRepDate.getText())))));
        q3.addActionListener(e -> showRes(safeQ(DatabaseHelper::getQuery3_AvgIncrease)));
        q4.addActionListener(e -> showRes(safeQ(() -> DatabaseHelper.getQuery4_EmployeeHistory(Integer.parseInt(txtRepID.getText())))));
        q5.addActionListener(e -> showRes(safeQ(() -> DatabaseHelper.getQuery5_TotalCost(LocalDate.parse(txtRepDate.getText())))));

        tabbedPane.addTab("Hire", adminPanel);
        tabbedPane.addTab("Actions", actionPanel);
        tabbedPane.addTab("Payroll", payrollPanel);
        tabbedPane.addTab("Reports", reportPanel);

        add(tabbedPane);
    }

    // Helper stuff to run queries easily
    private interface QA { String run() throws Exception;
    }
    private String safeQ(QA a) { try { return a.run();
    } catch (Exception e) { return "Err: " + e.getMessage();
    } }
    private void showRes(String s) { JOptionPane.showMessageDialog(this, new JScrollPane(new JTextArea(s, 15, 40)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PayrollFrame().setVisible(true));
    }
}