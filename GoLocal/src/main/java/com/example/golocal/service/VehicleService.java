package com.example.golocal.service;

import com.example.golocal.entity.Vehicle;
import com.example.golocal.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public Vehicle createVehicle(Vehicle vehicle) {
        return vehicleRepository.save(vehicle);
    }

    public List<Vehicle> findAllVehicles() {
        return vehicleRepository.findAll();
    }

    public List<Vehicle> findByLocation(String location) {
        return vehicleRepository.findByLocationContainingIgnoreCase(location);
    }

    public Vehicle updateVehicle(Long id, Vehicle vehicle) {
        Vehicle existing = vehicleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
        existing.setType(vehicle.getType());
        existing.setBrand(vehicle.getBrand());
        existing.setPricePerDay(vehicle.getPricePerDay());
        existing.setLocation(vehicle.getLocation());
        existing.setImageUrl(vehicle.getImageUrl());
        existing.setOwner(vehicle.getOwner());
        return vehicleRepository.save(existing);
    }

    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id);
    }
}