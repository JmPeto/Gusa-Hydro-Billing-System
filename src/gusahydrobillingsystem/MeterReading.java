/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gusahydrobillingsystem;

/**
 *
 * @author JOHN MARK
 */
import java.util.Date;

public class MeterReading {
    private int readingId;
    private int customerId;
    private String customerName;
    private Date readingDate;
    private double previousReading;
    private double currentReading;
    private double consumption;
    private String recordedBy;

    // Constructor
    public MeterReading(int readingId, int customerId, String customerName, Date readingDate, double previousReading,
                        double currentReading, double consumption, String recordedBy) {
        this.readingId = readingId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.readingDate = readingDate;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.consumption = consumption;
        this.recordedBy = recordedBy;
    }

    // Getters
    public int getReadingId() { return readingId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Date getReadingDate() { return readingDate; }
    public double getPreviousReading() { return previousReading; }
    public double getCurrentReading() { return currentReading; }
    public double getConsumption() { return consumption; }
    public String getRecordedBy() { return recordedBy; }

    // Setters
    public void setPreviousReading(double previousReading) { this.previousReading = previousReading; }
    public void setCurrentReading(double currentReading) { this.currentReading = currentReading; }
    public void setConsumption(double consumption) { this.consumption = consumption; }
}
    
    

