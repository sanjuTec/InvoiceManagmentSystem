package ui;

import dao.ItemDAO;
import model.Item;
import util.Category;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class AddItemPanel extends JPanel {
    private JTextField txtName = new JTextField(15);
    private JTextField txtCode = new JTextField(15);
    private JTextField txtCost = new JTextField(15);
    private JTextField txtWholeSale = new JTextField(15);
    private JTextField txtRetail = new JTextField(15);
    private JTextField txtLblPrice = new JTextField(15);
    private JTextField txtCredit = new JTextField(15);
    private JComboBox<String> cmbCategory;
    private JComboBox<String> cmbStatus;
    private JLabel lblImagePreview = new JLabel("No image selected");
    private File selectedImageFile = null;
    private JButton btnSelectImage = new JButton("Select Image");
    private JButton btnSave = new JButton("Save Item");
    private boolean isUpdate = false;
    private String originalItemCode = null;
    private JFrame parentFrame;
    public AddItemPanel() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        initComponents();
    }
    public void setParentFrame(JFrame frame) {
        this.parentFrame = frame;
    }
    private void initComponents() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 20);

        // Category Combo
        cmbCategory = new JComboBox<>();
        cmbCategory.addItem("Select Category");
        for (Category c : Category.values()) {
            cmbCategory.addItem(c.getName());
        }

        cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive"});
        // Add all fields
        int row = 0;
        addRow(this, gbc, row++, "Item Name:", txtName, labelFont, fieldFont);
        addRow(this, gbc, row++, "Item Code:", txtCode, labelFont, fieldFont);
        addRow(this, gbc, row++, "Item Category:", cmbCategory, labelFont, fieldFont);
        addRow(this, gbc, row++, "Cost:", txtCost, labelFont, fieldFont);
        addRow(this, gbc, row++, "Wholesale Price:", txtWholeSale, labelFont, fieldFont);
        addRow(this, gbc, row++, "Retail Price:", txtRetail, labelFont, fieldFont);
        addRow(this, gbc, row++, "Label Price:", txtLblPrice, labelFont, fieldFont);
        addRow(this, gbc, row++, "Credit Price:", txtCredit, labelFont, fieldFont);
        addRow(this, gbc, row++, "Status:", cmbStatus, labelFont, fieldFont);
        // Image selection
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.WEST;
        JLabel lblImage = new JLabel("Item Image:");
        lblImage.setFont(labelFont);
        add(lblImage, gbc);

        gbc.gridx = 1;
        btnSelectImage.setFont(fieldFont);
        btnSelectImage.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSelectImage.addActionListener(e -> selectImage());
        add(btnSelectImage, gbc);

        gbc.gridx = 1; gbc.gridy = ++row;
        lblImagePreview.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblImagePreview.setForeground(Color.DARK_GRAY);
        add(lblImagePreview, gbc);

        // Save button
        gbc.gridx = 0; gbc.gridy = ++row; gbc.gridwidth = 2;
        btnSave.setFont(buttonFont);
        btnSave.setBackground(new Color(0,2,55));
        btnSave.setForeground(Color.WHITE);
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.addActionListener(e -> saveItem());
        add(btnSave, gbc);
    }

    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Item Image");
        int result = fileChooser.showOpenDialog(this);
        if(result == JFileChooser.APPROVE_OPTION){
            selectedImageFile = fileChooser.getSelectedFile();
            lblImagePreview.setText(selectedImageFile.getName());
        }
    }

    private void saveItem() {
        try {

            if(txtName.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Name!"); return; }
            if(txtCode.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Code!"); return; }
            if(txtCost.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Cost!"); return; }
            if(cmbCategory.getSelectedIndex() == 0) { JOptionPane.showMessageDialog(this, "Select Category!"); return; }
            if(selectedImageFile == null) { JOptionPane.showMessageDialog(this, "Select Image!"); return; }

            double cost = Double.parseDouble(txtCost.getText().trim());
            double wholesale = Double.parseDouble(txtWholeSale.getText().trim());
            double retail = Double.parseDouble(txtRetail.getText().trim());
            double label = Double.parseDouble(txtLblPrice.getText().trim());
            double credit = Double.parseDouble(txtCredit.getText().trim());

            Item item = new Item();
            item.setItemName(txtName.getText().trim());
            item.setItemCode(txtCode.getText().trim());
            item.setCost(cost);
            item.setWholesalePrice(wholesale);
            item.setRetailPrice(retail);
            item.setLabelPrice(label);
            item.setCreditPrice(credit);
            item.setCategoryId(Category.fromName(cmbCategory.getSelectedItem().toString()).getId());
            item.setStatus(cmbStatus.getSelectedItem().toString());
            item.setImagePath(selectedImageFile.getAbsolutePath());

            ItemDAO dao = new ItemDAO();

            if(isUpdate) {
                // Use original code to update record
                item.setItemCode(originalItemCode);
                dao.update(item);
                JOptionPane.showMessageDialog(this, "Item updated successfully!");

                if (parentFrame != null) {
                    parentFrame.dispose(); // CLOSES update window
                }
            } else {
                dao.save(item); // insert new item
                JOptionPane.showMessageDialog(this, "Item saved successfully!");
            }
            clearFields();
            isUpdate = false;
            originalItemCode = null;

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearFields() {
        txtName.setText(""); txtCode.setText(""); txtCost.setText(""); txtWholeSale.setText("");
        txtRetail.setText(""); txtLblPrice.setText(""); txtCredit.setText("");
        cmbCategory.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        lblImagePreview.setText("No image selected"); selectedImageFile = null;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int y, String labelText, JComponent field, Font labelFont, Font fieldFont){
        gbc.gridy = y; gbc.gridx = 0;
        JLabel lbl = new JLabel(labelText); lbl.setFont(labelFont);
        panel.add(lbl, gbc);
        gbc.gridx = 1; field.setFont(fieldFont);
        panel.add(field, gbc);
    }

    public void setItemData(Item item) {
        txtName.setText(item.getItemName());
        txtCode.setText(item.getItemCode());
        txtCost.setText(String.valueOf(item.getCost()));
        txtWholeSale.setText(String.valueOf(item.getWholesalePrice()));
        txtRetail.setText(String.valueOf(item.getRetailPrice()));
        txtLblPrice.setText(String.valueOf(item.getLabelPrice()));
        txtCredit.setText(String.valueOf(item.getCreditPrice()));
        cmbCategory.setSelectedItem(item.getCategoryName());
        cmbStatus.setSelectedItem(item.getStatus());
        if(item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            lblImagePreview.setText(new File(item.getImagePath()).getName());
            selectedImageFile = new File(item.getImagePath());
        }
        isUpdate = true;
        originalItemCode = item.getItemCode();
    }

}
