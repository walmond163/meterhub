package edu.testing.online.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.testing.online.Models.FixedService;
import edu.testing.online.Models.Payment;
import edu.testing.online.Repositories.PaymentRepository;

@Service
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final FixedServiceService fixedServiceService;

    public PaymentService(PaymentRepository paymentRepository, FixedServiceService fixedServiceService) {
        this.paymentRepository = paymentRepository;
        this.fixedServiceService = fixedServiceService;
    }

    public List<Payment> findByFixedServiceId(Long fixedServiceId) {
        return paymentRepository.findByFixedServiceIdOrderByPaymentDateDesc(fixedServiceId);
    }

    public Payment findById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    public Payment addPayment(Long fixedServiceId, BigDecimal amount, String period, 
                             String paymentDateStr, String notes) {
        FixedService service = fixedServiceService.findById(fixedServiceId);
        if (service == null) {
            throw new RuntimeException("Услуга не найдена");
        }

        Payment payment = new Payment();
        payment.setFixedService(service);
        payment.setAmount(amount);
        payment.setPeriod(period);
        payment.setPaymentDate(paymentDateStr != null && !paymentDateStr.isEmpty() 
            ? LocalDate.parse(paymentDateStr) 
            : LocalDate.now());
        payment.setNotes(notes);

        return paymentRepository.save(payment);
    }

    public Long updatePayment(Long paymentId, BigDecimal amount, String period, 
                             String paymentDateStr, String notes) {
        Payment existing = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Платёж не найден"));

        existing.setAmount(amount);
        existing.setPeriod(period);
        if (paymentDateStr != null && !paymentDateStr.isEmpty()) {
            existing.setPaymentDate(LocalDate.parse(paymentDateStr));
        }
        existing.setNotes(notes);

        paymentRepository.save(existing);
        return existing.getFixedService().getApartment().getId();
    }

    public void deletePayment(Long paymentId) {
        paymentRepository.deleteById(paymentId);
    }

    public BigDecimal sumPaymentsByService(Long serviceId, LocalDate start, LocalDate end) {
        BigDecimal sum = paymentRepository.sumByServiceAndDateRange(serviceId, start, end);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public BigDecimal sumPaymentsByApartment(Long apartmentId, LocalDate start, LocalDate end) {
        BigDecimal sum = paymentRepository.sumByApartmentAndDateRange(apartmentId, start, end);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public BigDecimal sumAllPaymentsByApartment(Long apartmentId) {
        BigDecimal sum = paymentRepository.sumAllByApartment(apartmentId);
        return sum != null ? sum : BigDecimal.ZERO;
    }

    public BigDecimal sumAllPaymentsByService(Long serviceId) {
        BigDecimal sum = paymentRepository.sumAllByService(serviceId);
        return sum != null ? sum : BigDecimal.ZERO;
    }
}