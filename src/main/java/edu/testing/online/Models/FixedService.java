package edu.testing.online.Models;

import java.math.BigDecimal;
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
@Table(name = "fixed_services")
public class FixedService {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "service_type", nullable = false, length = 30)
    private FixedServiceType serviceType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyAmount;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @ManyToOne
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(length = 255)
    private String notes;

    @Column(name = "provider_url", length = 255)
    private String providerUrl;
    
    @Column(name = "provider_login", length = 100)
    private String providerLogin;
    
    @Column(name = "encrypted_provider_password", length = 500)
    private String encryptedProviderPassword;

    @OneToMany(mappedBy = "fixedService", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paymentDate DESC")
    private List<Payment> payments = new ArrayList<>();

    @Transient
    private double totalCost;

    public enum FixedServiceType {
        GARBAGE("Вывоз мусора", "🗑️"),
        CAPITAL_REPAIR("Капитальный ремонт", "🏗️"),
        MAINTENANCE("Обслуживание дома", "🏠");

        private final String displayName;
        private final String icon;

        FixedServiceType(String displayName, String icon) {
            this.displayName = displayName;
            this.icon = icon;
        }

        public String getDisplayName() { return displayName; }
        public String getIcon() { return icon; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FixedServiceType getServiceType() { return serviceType; }
    public void setServiceType(FixedServiceType serviceType) { this.serviceType = serviceType; }
    public BigDecimal getMonthlyAmount() { return monthlyAmount; }
    public void setMonthlyAmount(BigDecimal monthlyAmount) { this.monthlyAmount = monthlyAmount; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
    public Apartment getApartment() { return apartment; }
    public void setApartment(Apartment apartment) { this.apartment = apartment; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getProviderUrl() { return providerUrl; }
    public void setProviderUrl(String providerUrl) { this.providerUrl = providerUrl; }
    public String getProviderLogin() { return providerLogin; }
    public void setProviderLogin(String providerLogin) { this.providerLogin = providerLogin; }
    public String getEncryptedProviderPassword() { return encryptedProviderPassword; }
    public void setEncryptedProviderPassword(String encryptedProviderPassword) { this.encryptedProviderPassword = encryptedProviderPassword; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
}