package edu.testing.online.Models;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "apartments")
public class Apartment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String address;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "management_company", length = 100)
    private String managementCompany;

    @Column(name = "management_company_phone", length = 20)
    private String managementCompanyPhone;

    @Column(length = 100)
    private String notes;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Meter> meters = new ArrayList<>();

    @OneToMany(mappedBy = "apartment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FixedService> fixedServices = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getManagementCompany() { return managementCompany; }
    public void setManagementCompany(String managementCompany) { this.managementCompany = managementCompany; }
    public String getManagementCompanyPhone() { return managementCompanyPhone; }
    public void setManagementCompanyPhone(String managementCompanyPhone) { this.managementCompanyPhone = managementCompanyPhone; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public List<Meter> getMeters() { return meters; }
    public void setMeters(List<Meter> meters) { this.meters = meters; }
    public List<FixedService> getFixedServices() { return fixedServices; }
    public void setFixedServices(List<FixedService> fixedServices) { this.fixedServices = fixedServices; }
}