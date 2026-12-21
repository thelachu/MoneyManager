package com.lachu.backend.service;

import com.lachu.backend.dto.CategoryDTO;
import com.lachu.backend.entity.Category;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ProfileService profileService;
    private final CategoryRepository categoryRepository;

    //Save Category
    public CategoryDTO saveCategory(CategoryDTO categoryDTO) {
        Profile profile = profileService.getCurrentProfile();

        if (categoryRepository.existsByNameAndProfileId(categoryDTO.getName(), profile.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category with this name already exists");
        }

        Category category = toEntity(categoryDTO, profile);
        category = categoryRepository.save(category);
        return toDTO(category);
    }

    //Get Categories for user
    public List<CategoryDTO> getCategoriesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        List<Category> categories = categoryRepository.findByProfileId(profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    //Get Categories by type
    public List<CategoryDTO> getCategoriesByTypeForCurrentUser(String type) {
        Profile profile = profileService.getCurrentProfile();
        List<Category> categories = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return categories.stream().map(this::toDTO).toList();
    }

    //Update Category
    public CategoryDTO updateCategory(Long categoryId, CategoryDTO categoryDTO) {
        Profile profile = profileService.getCurrentProfile();
        Category existingCategory = categoryRepository.findByIdAndProfileId(categoryId, profile.getId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setIcon(categoryDTO.getIcon());
        categoryRepository.save(existingCategory);
        return toDTO(existingCategory);
    }

    private Category toEntity(CategoryDTO categoryDTO, Profile profile) {
        return Category.builder()
                .name(categoryDTO.getName())
                .icon(categoryDTO.getIcon())
                .profile(profile)
                .type(categoryDTO.getType())
                .build();
    }

    private CategoryDTO toDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .profileId(category.getProfile() != null ? category.getProfile().getId() : null)
                .name(category.getName())
                .icon(category.getIcon())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .type(category.getType())
                .build();
    }


}
