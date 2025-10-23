/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gusahydrobillingsystem;

/**
 *
 * @author JOHN MARK
 */
public class Customer {
    private int customerId;
    private String accountNumber;
    private String fullName;
    private String email;
    private String address;
    private String contact;

    // Constructor
    public Customer(int customerId, String accountNumber, String fullName, String email, String address, String contact) {
        this.customerId = customerId;
        this.accountNumber = accountNumber;
        this.fullName = fullName;
        this.email = email;
        this.address = address;
        this.contact = contact;
    }

    // Getters
    public int getCustomerId() { return customerId; }
    public String getAccountNumber() { return accountNumber; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getContact() { return contact; }

    // Setters
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
    public void setContact(String contact) { this.contact = contact; }
    
}
