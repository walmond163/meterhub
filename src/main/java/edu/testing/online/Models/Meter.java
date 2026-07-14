package edu.testing.online.Models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "meters")
public class Meter {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MeterType type;

    @Column(name = "meter_number", length = 50)
    private String meterNumber;

    @Column(name = "installation_date")
    private LocalDate installationDate;

    @Column(name = "initial_reading")
    private double initialReading;

    @Column(name = "price")
    private Double price = 0.0;

    @ManyToOne
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @OneToMany(mappedBy = "meter", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("readingDate DESC, id DESC")
    private List<Reading> readings = new ArrayList<>();

    @Column(length = 255)
    private String notes;

    @Column(name = "provider_url", length = 255)
    private String providerUrl;
    
    @Column(name = "provider_login", length = 100)
    private String providerLogin;
    
    @Column(name = "encrypted_provider_password", length = 500)
    private String encryptedProviderPassword;

    @Transient
    private double currentReading;
    
    @Transient
    private LocalDate currentReadingDate;
    
    @Transient
    private double totalCost;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public MeterType getType() { return type; }
    public void setType(MeterType type) { this.type = type; }
    public String getMeterNumber() { return meterNumber; }
    public void setMeterNumber(String meterNumber) { this.meterNumber = meterNumber; }
    public LocalDate getInstallationDate() { return installationDate; }
    public void setInstallationDate(LocalDate installationDate) { this.installationDate = installationDate; }
    public double getInitialReading() { return initialReading; }
    public void setInitialReading(double initialReading) { this.initialReading = initialReading; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public List<Reading> getReadings() { return readings; }
    public void setReadings(List<Reading> readings) { this.readings = readings; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getProviderUrl() { return providerUrl; }
    public void setProviderUrl(String providerUrl) { this.providerUrl = providerUrl; }
    public String getProviderLogin() { return providerLogin; }
    public void setProviderLogin(String providerLogin) { this.providerLogin = providerLogin; }
    public String getEncryptedProviderPassword() { return encryptedProviderPassword; }
    public void setEncryptedProviderPassword(String encryptedProviderPassword) { this.encryptedProviderPassword = encryptedProviderPassword; }
    public double getCurrentReading() { return currentReading; }
    public void setCurrentReading(double currentReading) { this.currentReading = currentReading; }
    public LocalDate getCurrentReadingDate() { return currentReadingDate; }
    public void setCurrentReadingDate(LocalDate currentReadingDate) { this.currentReadingDate = currentReadingDate; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
}