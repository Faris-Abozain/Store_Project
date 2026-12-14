package com.store.service;

import com.store.exception.CategoryNotFoundException;
import com.store.exception.DuplicateNameException;
import com.store.exception.InsufficientStockException;
import com.store.exception.PriceChangeTooLargeException;
import com.store.exception.ProductNotFoundException;
import com.store.exception.SupplierNotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.ProductDto;
import com.store.web.dto.ProductRequest;
import com.store.web.dto.StockChangeRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(
            ProductRepository repository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository
    ) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<ProductDto> findAll() {
        return toDtoList(repository.findAll());
    }

    public ProductDto findById(Long id) {
        return toDto(getProduct(id));
    }

    public List<ProductDto> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new CategoryNotFoundException(categoryId);
        }
        return toDtoList(repository.findByCategoryId(categoryId));
    }

    public List<ProductDto> findBySupplierId(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new SupplierNotFoundException(supplierId);
        }
        return toDtoList(repository.findBySupplierId(supplierId));
    }

    @Transactional
    public ProductDto create(ProductRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("product", name);
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(name, request.price(), request.stock(), category, supplier);
        return toDto(repository.save(product));
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        String name = request.name().trim();
        if (!product.getName().equalsIgnoreCase(name) && repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("product", name);
        }

        int oldPrice = product.getPrice();
        int newPrice = request.price();
        if (2L * Math.abs((long) newPrice - oldPrice) > (long) oldPrice) {
            throw new PriceChangeTooLargeException(oldPrice, newPrice);
        }

        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        product.setName(name);
        product.setPrice(newPrice);
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toDto(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public ProductDto sell(Long id, StockChangeRequest request) {
        Product product = getProduct(id);
        int quantity = request.quantity();
        if (quantity > product.getStock()) {
            throw new InsufficientStockException(product.getName(), quantity, product.getStock());
        }
        product.setStock(product.getStock() - quantity);
        return toDto(repository.save(product));
    }

    @Transactional
    public ProductDto restock(Long id, StockChangeRequest request) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + request.quantity());
        return toDto(repository.save(product));
    }

    private Product getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private List<ProductDto> toDtoList(List<Product> products) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(toDto(product));
        }
        return result;
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSupplier().getId(),
                product.getSupplier().getName()
        );
    }
}
