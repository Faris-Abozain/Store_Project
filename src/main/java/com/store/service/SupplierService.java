package com.store.service;

import com.store.exception.DuplicateNameException;
import com.store.exception.ResourceInUseException;
import com.store.exception.SupplierNotFoundException;
import com.store.model.Supplier;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.SupplierDto;
import com.store.web.dto.SupplierRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository repository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<SupplierDto> findAll() {
        List<SupplierDto> result = new ArrayList<>();
        for (Supplier supplier : repository.findAll()) {
            result.add(toDto(supplier));
        }
        return result;
    }

    public SupplierDto findById(Long id) {
        return toDto(getSupplier(id));
    }

    @Transactional
    public SupplierDto create(SupplierRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("supplier", name);
        }
        Supplier supplier = new Supplier(name, normalizePhone(request.phone()), request.city().trim());
        return toDto(repository.save(supplier));
    }

    @Transactional
    public SupplierDto update(Long id, SupplierRequest request) {
        Supplier supplier = getSupplier(id);
        String name = request.name().trim();
        if (!supplier.getName().equalsIgnoreCase(name) && repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("supplier", name);
        }
        supplier.setName(name);
        supplier.setPhone(normalizePhone(request.phone()));
        supplier.setCity(request.city().trim());
        return toDto(repository.save(supplier));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new SupplierNotFoundException(id);
        }
        if (productRepository.existsBySupplierId(id)) {
            throw new ResourceInUseException("supplier", id);
        }
        repository.deleteById(id);
    }

    private Supplier getSupplier(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        return phone.trim();
    }

    private SupplierDto toDto(Supplier supplier) {
        return new SupplierDto(supplier.getId(), supplier.getName(), supplier.getPhone(), supplier.getCity());
    }
}
