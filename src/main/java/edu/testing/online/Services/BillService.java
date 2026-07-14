package edu.testing.online.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.testing.online.Models.Bill;
import edu.testing.online.Models.User;
import edu.testing.online.Models.UtilityProvider;
import edu.testing.online.Repositories.BillRepository;

@Service
public class BillService {
    
    private final BillRepository repository;
    private final UtilityProviderService providerService;

    public BillService(BillRepository repository, UtilityProviderService providerService) {
        this.repository = repository;
        this.providerService = providerService;
    }

    public List<Bill> findByUser(User user) {
        return repository.findByUserOrderByDueDateAsc(user);
    }

    public Bill findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Bill save(Long providerId, User user, BigDecimal amount, String period,
                     LocalDate issueDate, LocalDate dueDate, String pdfUrl, String notes) {
        UtilityProvider provider = providerService.findById(providerId);
        if (provider == null) {
            throw new RuntimeException("Поставщик не найден");
        }

        Bill bill = new Bill();
        bill.setProvider(provider);
        bill.setUser(user);
        bill.setAmount(amount);
        bill.setPeriod(period);
        bill.setIssueDate(issueDate);
        bill.setDueDate(dueDate);
        bill.setPdfUrl(pdfUrl);
        bill.setNotes(notes);
        bill.setStatus(Bill.BillStatus.UNPAID);

        return repository.save(bill);
    }

    public Bill markAsPaid(Long billId) {
        Bill bill = findById(billId);
        if (bill == null) {
            throw new RuntimeException("Счёт не найден");
        }
        bill.setStatus(Bill.BillStatus.PAID);
        return repository.save(bill);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public void updateOverdueBills(User user) {
        List<Bill> bills = repository.findByUserAndStatus(user, Bill.BillStatus.UNPAID);
        LocalDate today = LocalDate.now();
        
        for (Bill bill : bills) {
            if (bill.getDueDate() != null && bill.getDueDate().isBefore(today)) {
                bill.setStatus(Bill.BillStatus.OVERDUE);
                repository.save(bill);
            }
        }
    }
}