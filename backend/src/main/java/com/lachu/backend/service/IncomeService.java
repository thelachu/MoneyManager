package com.lachu.backend.service;

import com.lachu.backend.dto.IncomeDTO;
import com.lachu.backend.entity.Category;
import com.lachu.backend.entity.Income;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.repository.CategoryRepository;
import com.lachu.backend.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final CategoryRepository categoryRepository;
    private final IncomeRepository incomeRepository;
    private final ProfileService profileService;

    //Adding the income
    public IncomeDTO addIncome(IncomeDTO incomeDTO) {
        Profile profile = profileService.getCurrentProfile();
        Category category = categoryRepository
                .findByIdAndProfileId(incomeDTO.getCategoryId(), profile.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        Income income = toEntity(incomeDTO, profile, category);
        income = incomeRepository.save(income);
        return toDTO(income);
    }

    //Filter incomes
    public List<IncomeDTO> filterIncomes(LocalDate startDate, LocalDate endDate, String keyword) {
        Profile profile = profileService.getCurrentProfile();
        return incomeRepository
                .findByProfileIdAndDateBetweenAndNameContainingIgnoreCaseOrderByDateDesc(
                        profile.getId(), startDate, endDate, keyword)
                .stream().map(this::toDTO).toList();
    }

    //Get all incomes for the current month
    public List<IncomeDTO> getCurrentMonthIncomesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        LocalDate date = LocalDate.now();
        LocalDate startDate = date.withDayOfMonth(1);
        LocalDate endDate = date.withDayOfMonth(date.lengthOfMonth());
        return incomeRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate)
                .stream().map(this::toDTO).toList();
    }

    //Get latest 5 incomes for current user
    public List<IncomeDTO> getLatestIncomesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        return incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId())
                .stream().map(this::toDTO).toList();
    }

    //Delete income by id
    public void deleteIncome(Long incomeId) {
        Profile profile = profileService.getCurrentProfile();
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Income not found"));
        if (!income.getProfile().getId().equals(profile.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized to delete this");
        }
        incomeRepository.delete(income);
    }

    //Get total incomes of current user
    public BigDecimal getTotalIncomesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        BigDecimal total = incomeRepository.findTotalIncomeByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    private Income toEntity(IncomeDTO incomeDTO, Profile profile, Category category) {
        return Income.builder()
                .name(incomeDTO.getName())
                .icon(incomeDTO.getIcon())
                .amount(incomeDTO.getAmount())
                .date(incomeDTO.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private IncomeDTO toDTO(Income income) {
        return IncomeDTO.builder()
                .id(income.getId())
                .name(income.getName())
                .icon(income.getIcon())
                .categoryId(income.getCategory().getId())
                .categoryName(income.getCategory().getName())
                .amount(income.getAmount())
                .date(income.getDate())
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .build();
    }
}