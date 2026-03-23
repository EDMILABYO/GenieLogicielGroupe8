package com.edouard.groupe8;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class PersonGUI extends JFrame {
    private JTextField txtFirstName, txtLastName, txtStreet, txtCity, txtPostalCode, txtCountry, txtPhoneNumber, txtPhoneType, txtSearchId;
    private JButton btnSave, btnUpdate, btnDelete, btnClear, btnSearch;
    private JTable tablePersons;
    private DefaultTableModel tableModel;
    private int currentPersonId = 0;
    private int currentAddressId = 0;
    private int currentPhoneId = 0;
    
    public PersonGUI() {
        setTitle("Gestion des Personnes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Panel du haut avec le formulaire
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.NORTH);
        
        // Panel du centre avec les boutons et la recherche
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        
        // Panel des boutons (maintenant plus visible)
        JPanel buttonPanel = createButtonPanel();
        centerPanel.add(buttonPanel, BorderLayout.NORTH);
        
        // Panel de recherche
        JPanel searchPanel = createSearchPanel();
        centerPanel.add(searchPanel, BorderLayout.SOUTH);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Panel du bas avec le tableau
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.SOUTH);
        
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        refreshTable();
    }
    
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Informations de la Personne"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Ligne 0: Prénom et Nom
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Prénom:"), gbc);
        gbc.gridx = 1;
        txtFirstName = new JTextField(15);
        panel.add(txtFirstName, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Nom:"), gbc);
        gbc.gridx = 3;
        txtLastName = new JTextField(15);
        panel.add(txtLastName, gbc);
        
        // Ligne 1: Rue et Ville
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Rue:"), gbc);
        gbc.gridx = 1;
        txtStreet = new JTextField(15);
        panel.add(txtStreet, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Ville:"), gbc);
        gbc.gridx = 3;
        txtCity = new JTextField(15);
        panel.add(txtCity, gbc);
        
        // Ligne 2: Code Postal et Pays
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Code Postal:"), gbc);
        gbc.gridx = 1;
        txtPostalCode = new JTextField(15);
        panel.add(txtPostalCode, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Pays:"), gbc);
        gbc.gridx = 3;
        txtCountry = new JTextField(15);
        panel.add(txtCountry, gbc);
        
        // Ligne 3: Numéro Téléphone et Type
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Téléphone:"), gbc);
        gbc.gridx = 1;
        txtPhoneNumber = new JTextField(15);
        panel.add(txtPhoneNumber, gbc);
        
        gbc.gridx = 2;
        panel.add(new JLabel("Type Tél:"), gbc);
        gbc.gridx = 3;
        txtPhoneType = new JTextField(15);
        panel.add(txtPhoneType, gbc);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setBorder(BorderFactory.createTitledBorder("Actions"));
        panel.setBackground(new Color(240, 240, 240));
        
        btnSave = new JButton("Enregistrer");
        btnUpdate = new JButton("Modifier");
        btnDelete = new JButton("Supprimer");
        btnClear = new JButton("Effacer");
        
        // Taille des boutons
        Dimension buttonSize = new Dimension(120, 40);
        btnSave.setPreferredSize(buttonSize);
        btnUpdate.setPreferredSize(buttonSize);
        btnDelete.setPreferredSize(buttonSize);
        btnClear.setPreferredSize(buttonSize);
        
        // Couleurs
        btnSave.setBackground(new Color(76, 175, 80));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        
        btnUpdate.setBackground(new Color(33, 150, 243));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("Arial", Font.BOLD, 14));
        
        btnDelete.setBackground(new Color(244, 67, 54));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 14));
        
        btnClear.setBackground(new Color(255, 152, 0));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Bordures
        btnSave.setBorder(BorderFactory.createRaisedBevelBorder());
        btnUpdate.setBorder(BorderFactory.createRaisedBevelBorder());
        btnDelete.setBorder(BorderFactory.createRaisedBevelBorder());
        btnClear.setBorder(BorderFactory.createRaisedBevelBorder());
        
        btnSave.addActionListener(e -> savePerson());
        btnUpdate.addActionListener(e -> updatePerson());
        btnDelete.addActionListener(e -> deletePerson());
        btnClear.addActionListener(e -> clearFields());
        
        panel.add(btnSave);
        panel.add(btnUpdate);
        panel.add(btnDelete);
        panel.add(btnClear);
        
        return panel;
    }
    
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche"));
        panel.setBackground(new Color(220, 220, 220));
        
        panel.add(new JLabel("ID:"));
        txtSearchId = new JTextField(10);
        txtSearchId.setPreferredSize(new Dimension(100, 30));
        panel.add(txtSearchId);
        
        btnSearch = new JButton("Rechercher");
        btnSearch.setPreferredSize(new Dimension(120, 35));
        btnSearch.setBackground(new Color(63, 81, 181));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFont(new Font("Arial", Font.BOLD, 14));
        btnSearch.setBorder(BorderFactory.createRaisedBevelBorder());
        btnSearch.addActionListener(e -> searchPerson());
        panel.add(btnSearch);
        
        return panel;
    }
    
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Liste des Personnes"));
        panel.setPreferredSize(new Dimension(1150, 350));
        
        String[] columns = {"ID", "Prénom", "Nom", "Rue", "Ville", "Code Postal", "Pays", "Téléphone", "Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablePersons = new JTable(tableModel);
        tablePersons.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablePersons.setRowHeight(25);
        tablePersons.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tablePersons.getTableHeader().setBackground(new Color(200, 200, 200));
        
        tablePersons.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    loadSelectedPerson();
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tablePersons);
        scrollPane.setPreferredSize(new Dimension(1150, 300));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void savePerson() {
        if (!validateFields()) return;
        
        try {
            Address address = new Address();
            address.setStreet(txtStreet.getText());
            address.setCity(txtCity.getText());
            address.setPostalCode(txtPostalCode.getText());
            address.setCountry(txtCountry.getText());
            
            Phone phone = new Phone();
            phone.setPhoneNumber(txtPhoneNumber.getText());
            phone.setPhoneType(txtPhoneType.getText());
            
            Person person = new Person();
            person.setFirstName(txtFirstName.getText());
            person.setLastName(txtLastName.getText());
            person.setAddress(address);
            person.setPhone(phone);
            
            int result = person.save();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Personne enregistrée avec succès!");
                clearFields();
                refreshTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updatePerson() {
        if (currentPersonId == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une personne à modifier");
            return;
        }
        
        if (!validateFields()) return;
        
        try {
            Person person = new Person();
            person.setId(currentPersonId);
            person.setFirstName(txtFirstName.getText());
            person.setLastName(txtLastName.getText());
            
            Address address = new Address();
            address.setId(currentAddressId);
            address.setStreet(txtStreet.getText());
            address.setCity(txtCity.getText());
            address.setPostalCode(txtPostalCode.getText());
            address.setCountry(txtCountry.getText());
            person.setAddress(address);
            
            Phone phone = new Phone();
            phone.setId(currentPhoneId);
            phone.setPhoneNumber(txtPhoneNumber.getText());
            phone.setPhoneType(txtPhoneType.getText());
            person.setPhone(phone);
            
            int result = person.update();
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Personne modifiée avec succès!");
                clearFields();
                refreshTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la modification: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deletePerson() {
        if (currentPersonId == 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une personne à supprimer");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Voulez-vous vraiment supprimer cette personne?", 
            "Confirmation", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Person person = new Person();
                int result = person.delete(currentPersonId);
                if (result > 0) {
                    JOptionPane.showMessageDialog(this, "Personne supprimée avec succès!");
                    clearFields();
                    refreshTable();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la suppression: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void searchPerson() {
        String searchId = txtSearchId.getText().trim();
        if (searchId.isEmpty()) {
            refreshTable();
            return;
        }
        
        try {
            int id = Integer.parseInt(searchId);
            Person person = new Person();
            IPerson result = person.personGet(id);
            
            if (result != null && ((Person) result).getId() > 0) {
                DefaultTableModel model = (DefaultTableModel) tablePersons.getModel();
                model.setRowCount(0);
                
                Person p = (Person) result;
                model.addRow(new Object[]{
                    p.getId(), p.getFirstName(), p.getLastName(),
                    p.getAddress().getStreet(), p.getAddress().getCity(),
                    p.getAddress().getPostalCode(), p.getAddress().getCountry(),
                    p.getPhone().getPhoneNumber(), p.getPhone().getPhoneType()
                });
            } else {
                JOptionPane.showMessageDialog(this, "Aucune personne trouvée avec l'ID " + id);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un ID valide");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors de la recherche: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSelectedPerson() {
        int selectedRow = tablePersons.getSelectedRow();
        if (selectedRow >= 0) {
            currentPersonId = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
            txtFirstName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtLastName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtStreet.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtCity.setText(tableModel.getValueAt(selectedRow, 4).toString());
            txtPostalCode.setText(tableModel.getValueAt(selectedRow, 5).toString());
            txtCountry.setText(tableModel.getValueAt(selectedRow, 6).toString());
            txtPhoneNumber.setText(tableModel.getValueAt(selectedRow, 7).toString());
            txtPhoneType.setText(tableModel.getValueAt(selectedRow, 8).toString());
            
            // Récupérer les IDs depuis la base de données
            try {
                Person person = new Person();
                IPerson result = person.personGet(currentPersonId);
                if (result != null) {
                    Person p = (Person) result;
                    currentAddressId = p.getAddress().getId();
                    currentPhoneId = p.getPhone().getId();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private void refreshTable() {
        try {
            Person person = new Person();
            List<IPerson> persons = person.listPersons();
            
            tableModel.setRowCount(0);
            
            for (IPerson p : persons) {
                Person pers = (Person) p;
                tableModel.addRow(new Object[]{
                    pers.getId(), pers.getFirstName(), pers.getLastName(),
                    pers.getAddress().getStreet(), pers.getAddress().getCity(),
                    pers.getAddress().getPostalCode(), pers.getAddress().getCountry(),
                    pers.getPhone().getPhoneNumber(), pers.getPhone().getPhoneType()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement des données: " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearFields() {
        txtFirstName.setText("");
        txtLastName.setText("");
        txtStreet.setText("");
        txtCity.setText("");
        txtPostalCode.setText("");
        txtCountry.setText("");
        txtPhoneNumber.setText("");
        txtPhoneType.setText("");
        txtSearchId.setText("");
        
        currentPersonId = 0;
        currentAddressId = 0;
        currentPhoneId = 0;
        
        refreshTable();
    }
    
    private boolean validateFields() {
        if (txtFirstName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le prénom est obligatoire");
            txtFirstName.requestFocus();
            return false;
        }
        if (txtLastName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire");
            txtLastName.requestFocus();
            return false;
        }
        if (txtStreet.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La rue est obligatoire");
            txtStreet.requestFocus();
            return false;
        }
        if (txtCity.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La ville est obligatoire");
            txtCity.requestFocus();
            return false;
        }
        if (txtCountry.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le pays est obligatoire");
            txtCountry.requestFocus();
            return false;
        }
        if (txtPhoneNumber.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le numéro de téléphone est obligatoire");
            txtPhoneNumber.requestFocus();
            return false;
        }
        return true;
    }
}