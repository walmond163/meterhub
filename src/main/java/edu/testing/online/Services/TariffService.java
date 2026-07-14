package edu.testing.online.Services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.testing.online.Models.MeterType;
import edu.testing.online.Models.Tariff;
import edu.testing.online.Repositories.TariffRepository;

@Service
public class TariffService {
    
    private final TariffRepository tariffRepository;

    public TariffService(TariffRepository tariffRepository) {
        this.tariffRepository = tariffRepository;
    }

    public List<Tariff> findAll() {
        return tariffRepository.findAll();
    }

    public List<Tariff> findByMeterType(MeterType meterType) {
        return tariffRepository.findByMeterType(meterType);
    }

    public Tariff findById(Long id) {
        return tariffRepository.findById(id).orElse(null);
    }

    public Tariff findActiveTariff(MeterType meterType, LocalDate date) {
        return tariffRepository.findActiveTariffByMeterTypeAndDate(meterType, date).orElse(null);
    }

    public Tariff save(Tariff tariff) {
        return tariffRepository.save(tariff);
    }

    public void deleteById(Long id) {
        tariffRepository.deleteById(id);
    }

    public Tariff createNewTariff() {
        Tariff tariff = new Tariff();
        tariff.setValidFrom(LocalDate.now());
        return tariff;
    }

    public Tariff updateTariff(Long id, Tariff tariff) {
        tariff.setId(id);
        return tariffRepository.save(tariff);
    }
}