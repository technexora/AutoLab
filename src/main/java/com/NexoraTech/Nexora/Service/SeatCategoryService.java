package com.NexoraTech.Nexora.Service;

import com.NexoraTech.Nexora.DTO.CategoryRequest;
import com.NexoraTech.Nexora.Entity.SeatCategory;
import com.NexoraTech.Nexora.Repository.SeatCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatCategoryService {

    private final SeatCategoryRepository repository;

    private String toSlug(String value) {
        return value.trim()
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    @Transactional(readOnly = true)
    public List<SeatCategory> getAll() {
        return repository.findByDeletedFalseOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public SeatCategory getById(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found with ID: " + id
                ));
    }

    public SeatCategory create(CategoryRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name is required");
        }
        String name = request.getName().trim();
        if (repository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category \"" + name + "\" already exists");
        }

        String slug = (request.getSlug() != null && !request.getSlug().isBlank())
                ? toSlug(request.getSlug())
                : toSlug(name);

        if (repository.existsBySlugIgnoreCaseAndDeletedFalse(slug)) {
            slug = slug + "-" + System.currentTimeMillis() % 10000;
        }

        SeatCategory category = new SeatCategory();
        category.setName(name);
        category.setSlug(slug);
        category.setDescription(request.getDescription() != null && !request.getDescription().isBlank()
                ? request.getDescription().trim()
                : "Custom automotive seat upholstery style.");
        category.setActive(request.getActive() != null ? request.getActive() : true);
        category.setDeleted(false);

        return repository.save(category);
    }

    public SeatCategory update(Long id, CategoryRequest request) {
        SeatCategory category = getById(id);

        if (request.getName() != null && !request.getName().isBlank()) {
            String name = request.getName().trim();
            if (repository.existsByNameIgnoreCaseAndDeletedFalseAndIdNot(name, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Category \"" + name + "\" already exists");
            }
            category.setName(name);
            if (request.getSlug() == null || request.getSlug().isBlank()) {
                category.setSlug(toSlug(name));
            }
        }
        if (request.getSlug() != null && !request.getSlug().isBlank()) {
            category.setSlug(toSlug(request.getSlug()));
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription().trim());
        }
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }

        return repository.save(category);
    }

    public SeatCategory toggleActive(Long id) {
        SeatCategory category = getById(id);
        category.setActive(!Boolean.TRUE.equals(category.getActive()));
        return repository.save(category);
    }

    public void delete(Long id) {
        SeatCategory category = getById(id);
        category.setDeleted(true);
        repository.save(category);
    }
}
