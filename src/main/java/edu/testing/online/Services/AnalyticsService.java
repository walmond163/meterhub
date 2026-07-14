package edu.testing.online.Services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import edu.testing.online.Models.Apartment;
import edu.testing.online.Models.FixedService;
import edu.testing.online.Models.Meter;
import edu.testing.online.Models.MeterType;
import edu.testing.online.Models.Reading;
import edu.testing.online.Models.User;

@Service
public class AnalyticsService {
    
    private final ApartmentService apartmentService;
    private final ReadingService readingService;
    private final FixedServiceService fixedServiceService;
    private final PaymentService paymentService;

    public AnalyticsService(ApartmentService apartmentService, 
                           ReadingService readingService,
                           FixedServiceService fixedServiceService,
                           @Lazy PaymentService paymentService) {
        this.apartmentService = apartmentService;
        this.readingService = readingService;
        this.fixedServiceService = fixedServiceService;
        this.paymentService = paymentService;
    }

    public Map<String, Object> prepareOverallChartData(User user) {
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        Map<String, List<Double>> meterConsumption = new LinkedHashMap<>();
        Map<String, List<Double>> meterCosts = new LinkedHashMap<>();
        Map<String, List<Double>> fixedCosts = new LinkedHashMap<>();
        Map<String, Double> currentMonthCosts = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> totalCostsByMonth = new ArrayList<>();
        
        LocalDate now = LocalDate.now();
        
        for (MeterType type : MeterType.values()) {
            meterConsumption.put(type.getDisplayName(), new ArrayList<>());
            meterCosts.put(type.getDisplayName(), new ArrayList<>());
            currentMonthCosts.put(type.getDisplayName(), 0.0);
        }
        for (FixedService.FixedServiceType type : FixedService.FixedServiceType.values()) {
            fixedCosts.put(type.getDisplayName(), new ArrayList<>());
            currentMonthCosts.put(type.getDisplayName(), 0.0);
        }
        
        for (int i = 5; i >= -1; i--) {
            LocalDate month = now.minusMonths(i);
            LocalDate startOfMonth = month.withDayOfMonth(1);
            LocalDate endOfMonth = month.withDayOfMonth(month.lengthOfMonth());
            
            labels.add(formatMonth(month));
            
            boolean isCurrentMonth = month.getYear() == now.getYear() && month.getMonth() == now.getMonth();
            
            double monthTotal = 0;
            
            for (MeterType meterType : MeterType.values()) {
                double totalConsumption = 0;
                double totalCost = 0;
                
                for (Apartment apartment : apartments) {
                    for (Meter meter : apartment.getMeters()) {
                        if (meter.getType() == meterType) {
                            List<Reading> monthReadings = readingService.findReadingsByMeterAndMonth(
                                meter.getId(), startOfMonth, endOfMonth);
                            
                            for (Reading reading : monthReadings) {
                                totalConsumption += reading.getConsumption();
                                double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                                double cost = reading.getConsumption() * price;
                                totalCost += cost;
                                
                                if (isCurrentMonth) {
                                    currentMonthCosts.merge(meterType.getDisplayName(), cost, Double::sum);
                                }
                            }
                        }
                    }
                }
                
                meterConsumption.get(meterType.getDisplayName()).add(totalConsumption);
                meterCosts.get(meterType.getDisplayName()).add(totalCost);
                monthTotal += totalCost;
            }
            
            for (FixedService.FixedServiceType serviceType : FixedService.FixedServiceType.values()) {
                double totalPayments = 0;
                
                for (Apartment apartment : apartments) {
                    for (FixedService service : apartment.getFixedServices()) {
                        if (service.getServiceType() == serviceType) {
                            BigDecimal sum = paymentService.sumPaymentsByService(
                                service.getId(), startOfMonth, endOfMonth);
                            double paymentAmount = sum.doubleValue();
                            totalPayments += paymentAmount;
                            
                            if (isCurrentMonth) {
                                currentMonthCosts.merge(serviceType.getDisplayName(), paymentAmount, Double::sum);
                            }
                        }
                    }
                }
                
                fixedCosts.get(serviceType.getDisplayName()).add(totalPayments);
                monthTotal += totalPayments;
            }
            
            totalCostsByMonth.add(monthTotal);
        }
        
        meterConsumption.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        meterCosts.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        fixedCosts.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        currentMonthCosts.entrySet().removeIf(e -> e.getValue() == 0.0);
        
        Map<String, List<Double>> totalCosts = new LinkedHashMap<>();
        totalCosts.put("Всего", totalCostsByMonth);
        
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("meterConsumption", meterConsumption);
        result.put("meterCosts", meterCosts);
        result.put("fixedCosts", fixedCosts);
        result.put("totalCosts", totalCosts);
        result.put("currentMonthCosts", currentMonthCosts);
        
        return result;
    }

    public Map<String, Object> prepareApartmentChartData(Apartment apartment) {
        Map<String, List<Double>> meterConsumption = new LinkedHashMap<>();
        Map<String, List<Double>> meterCosts = new LinkedHashMap<>();
        Map<String, List<Double>> fixedCosts = new LinkedHashMap<>();
        Map<String, Double> currentMonthCosts = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Double> totalCostsByMonth = new ArrayList<>();
        
        LocalDate now = LocalDate.now();
        
        for (MeterType type : MeterType.values()) {
            meterConsumption.put(type.getDisplayName(), new ArrayList<>());
            meterCosts.put(type.getDisplayName(), new ArrayList<>());
            currentMonthCosts.put(type.getDisplayName(), 0.0);
        }
        for (FixedService.FixedServiceType type : FixedService.FixedServiceType.values()) {
            fixedCosts.put(type.getDisplayName(), new ArrayList<>());
            currentMonthCosts.put(type.getDisplayName(), 0.0);
        }
        
        for (int i = 5; i >= -1; i--) {
            LocalDate month = now.minusMonths(i);
            LocalDate startOfMonth = month.withDayOfMonth(1);
            LocalDate endOfMonth = month.withDayOfMonth(month.lengthOfMonth());
            
            labels.add(formatMonth(month));
            
            boolean isCurrentMonth = month.getYear() == now.getYear() && month.getMonth() == now.getMonth();
            
            double monthTotal = 0;
            
            for (MeterType meterType : MeterType.values()) {
                double totalConsumption = 0;
                double totalCost = 0;
                
                for (Meter meter : apartment.getMeters()) {
                    if (meter.getType() == meterType) {
                        List<Reading> monthReadings = readingService.findReadingsByMeterAndMonth(
                            meter.getId(), startOfMonth, endOfMonth);
                        
                        for (Reading reading : monthReadings) {
                            totalConsumption += reading.getConsumption();
                            double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                            double cost = reading.getConsumption() * price;
                            totalCost += cost;
                            
                            if (isCurrentMonth) {
                                currentMonthCosts.merge(meterType.getDisplayName(), cost, Double::sum);
                            }
                        }
                    }
                }
                
                meterConsumption.get(meterType.getDisplayName()).add(totalConsumption);
                meterCosts.get(meterType.getDisplayName()).add(totalCost);
                monthTotal += totalCost;
            }
            
            for (FixedService.FixedServiceType serviceType : FixedService.FixedServiceType.values()) {
                double totalPayments = 0;
                
                for (FixedService service : apartment.getFixedServices()) {
                    if (service.getServiceType() == serviceType) {
                        BigDecimal sum = paymentService.sumPaymentsByService(
                            service.getId(), startOfMonth, endOfMonth);
                        double paymentAmount = sum.doubleValue();
                        totalPayments += paymentAmount;
                        
                        if (isCurrentMonth) {
                            currentMonthCosts.merge(serviceType.getDisplayName(), paymentAmount, Double::sum);
                        }
                    }
                }
                
                fixedCosts.get(serviceType.getDisplayName()).add(totalPayments);
                monthTotal += totalPayments;
            }
            
            totalCostsByMonth.add(monthTotal);
        }
        
        meterConsumption.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        meterCosts.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        fixedCosts.entrySet().removeIf(e -> e.getValue().stream().allMatch(v -> v == 0));
        currentMonthCosts.entrySet().removeIf(e -> e.getValue() == 0.0);
        
        Map<String, List<Double>> totalCosts = new LinkedHashMap<>();
        totalCosts.put("Всего", totalCostsByMonth);
        
        Map<String, Object> result = new HashMap<>();
        result.put("labels", labels);
        result.put("meterConsumption", meterConsumption);
        result.put("meterCosts", meterCosts);
        result.put("fixedCosts", fixedCosts);
        result.put("totalCosts", totalCosts);
        result.put("currentMonthCosts", currentMonthCosts);
        
        return result;
    }

    public Map<String, Object> calculateOverallStatistics(User user) {
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        
        double totalConsumption = 0;
        double totalCost = 0;
        double totalCostAllTime = 0;
        double currentMonthCost = 0;
        int totalMeters = 0;
        int totalReadings = 0;
        int totalFixedServices = 0;
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        for (Apartment apartment : apartments) {
            for (Meter meter : apartment.getMeters()) {
                totalMeters++;
                
                List<Reading> monthReadings = readingService.findReadingsByMeterAndMonth(
                    meter.getId(), startOfMonth, endOfMonth);
                totalReadings += monthReadings.size();
                
                for (Reading reading : monthReadings) {
                    totalConsumption += reading.getConsumption();
                    double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                    double cost = reading.getConsumption() * price;
                    totalCost += cost;
                    currentMonthCost += cost;
                }
                
                List<Reading> allReadings = readingService.findAllByMeter(meter);
                for (Reading reading : allReadings) {
                    double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                    totalCostAllTime += reading.getConsumption() * price;
                }
            }
            
            for (FixedService service : apartment.getFixedServices()) {
                totalFixedServices++;
                
                BigDecimal sumMonth = paymentService.sumPaymentsByService(
                    service.getId(), startOfMonth, endOfMonth);
                double amountMonth = sumMonth.doubleValue();
                currentMonthCost += amountMonth;
                totalCost += amountMonth;
                
                BigDecimal sumAll = paymentService.sumAllPaymentsByService(service.getId());
                totalCostAllTime += sumAll.doubleValue();
            }
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConsumption", totalConsumption);
        stats.put("totalCost", totalCost);
        stats.put("totalCostAllTime", totalCostAllTime);
        stats.put("currentMonthCost", currentMonthCost);
        stats.put("totalApartments", apartments.size());
        stats.put("totalMeters", totalMeters);
        stats.put("totalReadings", totalReadings);
        stats.put("totalFixedServices", totalFixedServices);
        
        return stats;
    }

    public Map<String, Object> calculateApartmentStatistics(Apartment apartment) {
        double totalConsumption = 0;
        double totalCost = 0;
        double totalCostAllTime = 0;
        double currentMonthCost = 0;
        int totalMeters = apartment.getMeters().size();
        int totalReadings = 0;
        int totalFixedServices = apartment.getFixedServices().size();
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        for (Meter meter : apartment.getMeters()) {
            List<Reading> monthReadings = readingService.findReadingsByMeterAndMonth(
                meter.getId(), startOfMonth, endOfMonth);
            totalReadings += monthReadings.size();
            
            for (Reading reading : monthReadings) {
                totalConsumption += reading.getConsumption();
                double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                double cost = reading.getConsumption() * price;
                totalCost += cost;
                currentMonthCost += cost;
            }
            
            List<Reading> allReadings = readingService.findAllByMeter(meter);
            for (Reading reading : allReadings) {
                double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                totalCostAllTime += reading.getConsumption() * price;
            }
        }
        
        for (FixedService service : apartment.getFixedServices()) {
            BigDecimal sumMonth = paymentService.sumPaymentsByService(
                service.getId(), startOfMonth, endOfMonth);
            double amountMonth = sumMonth.doubleValue();
            currentMonthCost += amountMonth;
            totalCost += amountMonth;
            
            BigDecimal sumAll = paymentService.sumAllPaymentsByService(service.getId());
            totalCostAllTime += sumAll.doubleValue();
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalConsumption", totalConsumption);
        stats.put("totalCost", totalCost);
        stats.put("totalCostAllTime", totalCostAllTime);
        stats.put("currentMonthCost", currentMonthCost);
        stats.put("totalMeters", totalMeters);
        stats.put("totalReadings", totalReadings);
        stats.put("totalFixedServices", totalFixedServices);
        
        return stats;
    }

    public double calculateCurrentMonthCost(User user) {
        List<Apartment> apartments = apartmentService.findAllByUser(user);
        double total = 0;
        
        LocalDate now = LocalDate.now();
        LocalDate startOfMonth = now.withDayOfMonth(1);
        LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        
        for (Apartment apartment : apartments) {
            for (Meter meter : apartment.getMeters()) {
                List<Reading> monthReadings = readingService.findReadingsByMeterAndMonth(
                    meter.getId(), startOfMonth, endOfMonth);
                
                for (Reading reading : monthReadings) {
                    double price = reading.getPrice() != null ? reading.getPrice() : 0.0;
                    total += reading.getConsumption() * price;
                }
            }
            
            for (FixedService service : apartment.getFixedServices()) {
                BigDecimal sum = paymentService.sumPaymentsByService(
                    service.getId(), startOfMonth, endOfMonth);
                total += sum.doubleValue();
            }
        }
        
        return total;
    }

    private String formatMonth(LocalDate date) {
        String month = date.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, new Locale("ru", "RU"));
        return month + " " + date.getYear();
    }
}