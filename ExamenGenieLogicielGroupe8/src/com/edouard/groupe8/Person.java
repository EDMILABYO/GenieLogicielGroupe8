package com.edouard.groupe8;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.edouard.groupe8.DatabaseConnection;

public class Person implements IPerson {
    private int id;
    private String firstName;
    private String lastName;
    private Address address;
    private Phone phone;
    
    public Person() {
    }
    
    public Person(int id, String firstName, String lastName, Address address, Phone phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.phone = phone;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public Address getAddress() {
        return address;
    }
    
    public void setAddress(Address address) {
        this.address = address;
    }
    
    public Phone getPhone() {
        return phone;
    }
    
    public void setPhone(Phone phone) {
        this.phone = phone;
    }
    
    public int getAddressId() {
        return this.address != null ? this.address.getId() : 0;
    }

    public int getPhoneId() {
        return this.phone != null ? this.phone.getId() : 0;
    }
    
    @Override
    public int save() throws SQLException {
        String sql = "{CALL sp_insert_person(?, ?, ?, ?, ?, ?, ?, ?)}";
        
        try (CallableStatement cs = DatabaseConnection.getConnection().prepareCall(sql)) {
            cs.setString(1, this.firstName);
            cs.setString(2, this.lastName);
            cs.setString(3, this.address.getStreet());
            cs.setString(4, this.address.getCity());
            cs.setString(5, this.address.getPostalCode());
            cs.setString(6, this.address.getCountry());
            cs.setString(7, this.phone.getPhoneNumber());
            cs.setString(8, this.phone.getPhoneType());
            
            ResultSet rs = cs.executeQuery();
            if (rs.next()) {
                this.id = rs.getInt("newPersonId");
            }
            
            return this.id > 0 ? 1 : 0;
        } catch (SQLException e) {
            throw e;
        }
    }
    
    @Override
    public int update() throws SQLException {
        String sqlPerson = "UPDATE person SET firstName = ?, lastName = ? WHERE id = ?";
        String sqlAddress = "UPDATE address SET street = ?, city = ?, postalCode = ?, country = ? WHERE id = ?";
        String sqlPhone = "UPDATE phone SET phoneNumber = ?, phoneType = ? WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            try (PreparedStatement psPerson = conn.prepareStatement(sqlPerson);
                 PreparedStatement psAddress = conn.prepareStatement(sqlAddress);
                 PreparedStatement psPhone = conn.prepareStatement(sqlPhone)) {
                
                psPerson.setString(1, this.firstName);
                psPerson.setString(2, this.lastName);
                psPerson.setInt(3, this.id);
                int resultPerson = psPerson.executeUpdate();
                
                psAddress.setString(1, this.address.getStreet());
                psAddress.setString(2, this.address.getCity());
                psAddress.setString(3, this.address.getPostalCode());
                psAddress.setString(4, this.address.getCountry());
                psAddress.setInt(5, this.address.getId());
                int resultAddress = psAddress.executeUpdate();
                
                psPhone.setString(1, this.phone.getPhoneNumber());
                psPhone.setString(2, this.phone.getPhoneType());
                psPhone.setInt(3, this.phone.getId());
                int resultPhone = psPhone.executeUpdate();
                
                if (resultPerson < 1 || resultAddress < 1 || resultPhone < 1) {
                    conn.rollback();
                    throw new IllegalArgumentException(String.format("Invalid ID provided: '%s'.", this.id));
                }
                
                conn.commit();
                return resultPerson;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw e;
        }
    }
    
    @Override
    public int delete(int id) throws SQLException {
        String sqlSelect = "SELECT addressId, phoneId FROM person WHERE id = ?";
        String sqlDeletePerson = "DELETE FROM person WHERE id = ?";
        String sqlDeleteAddress = "DELETE FROM address WHERE id = ?";
        String sqlDeletePhone = "DELETE FROM phone WHERE id = ?";
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            int addressId = 0;
            int phoneId = 0;
            
            try (PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {
                psSelect.setInt(1, id);
                ResultSet rs = psSelect.executeQuery();
                
                if (rs.next()) {
                    addressId = rs.getInt("addressId");
                    phoneId = rs.getInt("phoneId");
                }
            }
            
            try (PreparedStatement psDeletePerson = conn.prepareStatement(sqlDeletePerson)) {
                psDeletePerson.setInt(1, id);
                int resultPerson = psDeletePerson.executeUpdate();
                
                if (resultPerson < 1) {
                    conn.rollback();
                    throw new IllegalArgumentException(String.format("Invalid ID provided: '%s'.", id));
                }
            }
            
            if (addressId > 0) {
                try (PreparedStatement psDeleteAddress = conn.prepareStatement(sqlDeleteAddress)) {
                    psDeleteAddress.setInt(1, addressId);
                    psDeleteAddress.executeUpdate();
                }
            }
            
            if (phoneId > 0) {
                try (PreparedStatement psDeletePhone = conn.prepareStatement(sqlDeletePhone)) {
                    psDeletePhone.setInt(1, phoneId);
                    psDeletePhone.executeUpdate();
                }
            }
            
            conn.commit();
            return 1;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
            }
        }
    }
    
    @Override
    public List<IPerson> listPersons() throws SQLException {
        String sql = "{CALL sp_get_all_persons()}";
        List<IPerson> lstPersons = new ArrayList<>();
        
        try (CallableStatement cs = DatabaseConnection.getConnection().prepareCall(sql)) {
            ResultSet rs = cs.executeQuery();
            
            while (rs.next()) {
                Person person = new Person();
                Address address = new Address();
                Phone phone = new Phone();
                
                person.setId(rs.getInt("id"));
                person.setFirstName(rs.getString("firstName"));
                person.setLastName(rs.getString("lastName"));
                
                address.setId(rs.getInt("addressId"));
                address.setStreet(rs.getString("street"));
                address.setCity(rs.getString("city"));
                address.setPostalCode(rs.getString("postalCode"));
                address.setCountry(rs.getString("country"));
                person.setAddress(address);
                
                phone.setId(rs.getInt("phoneId"));
                phone.setPhoneNumber(rs.getString("phoneNumber"));
                phone.setPhoneType(rs.getString("phoneType"));
                person.setPhone(phone);
                
                lstPersons.add(person);
            }
            return lstPersons;
        }
    }
    
    @Override
    public IPerson personGet(int id) throws SQLException {
        String sql = "{CALL sp_get_person_by_id(?)}";
        Person person = new Person();
        
        try (CallableStatement cs = DatabaseConnection.getConnection().prepareCall(sql)) {
            cs.setInt(1, id);
            ResultSet rs = cs.executeQuery();
            
            if (rs.next()) {
                Address address = new Address();
                Phone phone = new Phone();
                
                person.setId(rs.getInt("id"));
                person.setFirstName(rs.getString("firstName"));
                person.setLastName(rs.getString("lastName"));
                
                address.setId(rs.getInt("addressId"));
                address.setStreet(rs.getString("street"));
                address.setCity(rs.getString("city"));
                address.setPostalCode(rs.getString("postalCode"));
                address.setCountry(rs.getString("country"));
                person.setAddress(address);
                
                phone.setId(rs.getInt("phoneId"));
                phone.setPhoneNumber(rs.getString("phoneNumber"));
                phone.setPhoneType(rs.getString("phoneType"));
                person.setPhone(phone);
            }
            return person;
        }
    }
    
    @Override
    public int getLastId() throws SQLException {
        int lastID = 0;
        String sql = "SELECT MAX(id) AS lastId FROM person";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String result = rs.getString("lastId");
                if (result == null) {
                    lastID = 1;
                } else {
                    lastID = Integer.parseInt(result) + 1;
                }
            }
        }
        return lastID;
    }
    
    @Override
    public String toString() {
        return String.format("Person: %s %s, %s, %s", 
            this.firstName, this.lastName, 
            this.address.toString(), this.phone.toString());
    }
}