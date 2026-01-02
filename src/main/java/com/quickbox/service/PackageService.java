package com.quickbox.service;

import com.quickbox.model.Package;
import com.quickbox.repository.PackageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PackageService {
    
    @Autowired
    private PackageRepository packageRepository;
    
    public Package createPackage(Package packageEntity) {
        return packageRepository.save(packageEntity);
    }
    
    public Optional<Package> trackPackage(String trackingId) {
        return packageRepository.findByTrackingId(trackingId);
    }
    
    public List<Package> getAllPackages() {
        return packageRepository.findAll();
    }
    
    public Package getPackageById(Long id) {
        return packageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Package not found with id: " + id));
    }
    
    public Package updatePackageStatus(Long id, Package.PackageStatus status) {
        Package packageEntity = getPackageById(id);
        packageEntity.setStatus(status);
        if (status == Package.PackageStatus.DELIVERED) {
            packageEntity.setDeliveredAt(java.time.LocalDateTime.now());
        }
        return packageRepository.save(packageEntity);
    }
    
    public void deletePackage(Long id) {
        packageRepository.deleteById(id);
    }
}



