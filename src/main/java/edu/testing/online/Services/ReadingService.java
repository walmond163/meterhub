package edu.testing.online.Services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import edu.testing.online.Models.Meter;
import edu.testing.online.Models.Reading;
import edu.testing.online.Repositories.ReadingRepository;

@Service
public class ReadingService {
    
    private final ReadingRepository readingRepository;
    private final MeterService meterService;

    public ReadingService(ReadingRepository readingRepository, @Lazy MeterService meterService) {
        this.readingRepository = readingRepository;
        this.meterService = meterService;
    }

    public List<Reading> findAllByMeter(Meter meter) {
        return readingRepository.findByMeterIdOrderByReadingDateDesc(meter.getId());
    }

    public Optional<Reading> findLatestByMeterId(Long meterId) {
        return readingRepository.findFirstByMeterIdOrderByReadingDateDescIdDesc(meterId);
    }

    public List<Reading> findReadingsByMeterAndMonth(Long meterId, LocalDate start, LocalDate end) {
        return readingRepository.findByMeterIdAndReadingDateBetween(meterId, start, end);
    }

    public Reading findById(Long id) {
        return readingRepository.findById(id).orElse(null);
    }

    public Reading addReading(Meter meter, double value, LocalDate date, Double price, String photoUrl, String notes) {
        Reading reading = new Reading();
        reading.setMeter(meter);
        reading.setValue(round(value, 3));
        reading.setReadingDate(date != null ? date : LocalDate.now());
        reading.setPrice(price != null ? price : 0.0);
        reading.setPhotoUrl(photoUrl);
        reading.setNotes(notes);
        reading.setConsumption(calculateConsumption(meter, value, reading.getReadingDate(), null));
        return readingRepository.save(reading);
    }

    public Reading addReadingByMeterId(Long meterId, double value, Double price, String readingDateStr, String notes) {
        Meter meter = meterService.findById(meterId);
        if (meter == null) {
            throw new RuntimeException("Счётчик не найден");
        }
        LocalDate date = (readingDateStr != null && !readingDateStr.isEmpty()) 
            ? LocalDate.parse(readingDateStr) 
            : LocalDate.now();
        return addReading(meter, value, date, price, null, notes);
    }

    public Long updateReading(Long id, double newValue, Double price, String readingDateStr, String notes) {
        Reading existing = readingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Показание не найдено"));
        Long apartmentId = existing.getMeter().getApartment().getId();
        
        LocalDate oldDate = existing.getReadingDate();
        LocalDate newDate = (readingDateStr != null && !readingDateStr.isEmpty()) 
            ? LocalDate.parse(readingDateStr) 
            : oldDate;
        
        existing.setValue(round(newValue, 3));
        existing.setPrice(price != null ? price : existing.getPrice());
        existing.setNotes(notes);
        existing.setReadingDate(newDate);
        
        double newConsumption = calculateConsumption(existing.getMeter(), newValue, newDate, id);
        existing.setConsumption(round(newConsumption, 3));
        
        readingRepository.save(existing);
        recalculateSubsequentReadings(existing.getMeter().getId(), newDate, id);
        
        return apartmentId;
    }

    private void recalculateSubsequentReadings(Long meterId, LocalDate afterDate, Long currentId) {
        List<Reading> subsequentReadings = readingRepository.findReadingsAfterDate(meterId, afterDate, currentId);
        
        for (Reading reading : subsequentReadings) {
            double newConsumption = calculateConsumption(reading.getMeter(), reading.getValue(), reading.getReadingDate(), reading.getId());
            reading.setConsumption(round(newConsumption, 3));
            readingRepository.save(reading);
        }
    }

    public Long deleteReadingAndGetApartmentId(Long readingId) {
        Reading reading = readingRepository.findById(readingId)
            .orElseThrow(() -> new RuntimeException("Показание не найдено"));
        Long apartmentId = reading.getMeter().getApartment().getId();
        LocalDate readingDate = reading.getReadingDate();
        Long meterId = reading.getMeter().getId();
        
        readingRepository.deleteById(readingId);
        recalculateSubsequentReadings(meterId, readingDate, readingId);
        
        return apartmentId;
    }

    private double calculateConsumption(Meter meter, double newValue, LocalDate currentDate, Long currentId) {
        List<Reading> previousReadings = readingRepository.findPreviousReadings(
            meter.getId(), currentDate, currentId != null ? currentId : Long.MAX_VALUE);
        
        double previousValue = previousReadings.isEmpty() ? 0 : previousReadings.get(0).getValue();
        double consumption = newValue - previousValue;
        return consumption >= 0 ? round(consumption, 3) : 0;
    }

    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
}