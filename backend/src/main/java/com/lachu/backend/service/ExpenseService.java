package com.lachu.backend.service;

import com.lachu.backend.dto.ExpenseDTO;
import com.lachu.backend.entity.Category;
import com.lachu.backend.entity.Expense;
import com.lachu.backend.entity.Profile;
import com.lachu.backend.repository.CategoryRepository;
import com.lachu.backend.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final ProfileService profileService;

    //Adding the expense
    public ExpenseDTO addExpense(ExpenseDTO expenseDTO) {
        Profile profile = profileService.getCurrentProfile();
        Category category = categoryRepository
                .findByIdAndProfileId(expenseDTO.getCategoryId(), profile.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        Expense expense = toEntity(expenseDTO, profile, category);
        expense = expenseRepository.save(expense);
        return toDTO(expense);
    }

    //Get all expenses for the current month
    public List<ExpenseDTO> getCurrentMonthExpensesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        LocalDate date = LocalDate.now();
        LocalDate startDate = date.withDayOfMonth(1);
        LocalDate endDate = date.withDayOfMonth(date.lengthOfMonth());
        return expenseRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate)
                .stream().map(this::toDTO).toList();
    }

    //Delete expense by id
    public void deleteExpense(Long expenseId) {
        Profile profile = profileService.getCurrentProfile();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));
        if (!expense.getProfile().getId().equals(profile.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized to delete this");
        }
        expenseRepository.delete(expense);
    }

    //Filter expenses
    public List<ExpenseDTO> filterExpenses(LocalDate startDate, LocalDate endDate, String keyword) {
        Profile profile = profileService.getCurrentProfile();
        return expenseRepository
                .findByProfileIdAndDateBetweenAndNameContainingIgnoreCaseOrderByDateDesc(
                        profile.getId(), startDate, endDate, keyword)
                .stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseDTO> getExpensesForUserOnDate(Long profileId, LocalDate date) {
        return expenseRepository.findByProfileIdAndDate(profileId, date)
                .stream().map(this::toDTO).toList();
    }
    //Get latest 5 expenses for current user
    public List<ExpenseDTO> getLatestExpensesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        return expenseRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId())
                .stream().map(this::toDTO).toList();
    }

    //Get total expenses of current user
    public BigDecimal getTotalExpensesForCurrentUser() {
        Profile profile = profileService.getCurrentProfile();
        BigDecimal total = expenseRepository.findTotalExpenseByProfileId(profile.getId());
        return total != null ? total : BigDecimal.ZERO;
    }

    private Expense toEntity(ExpenseDTO expenseDTO, Profile profile, Category category) {
        return Expense.builder()
                .name(expenseDTO.getName())
                .icon(expenseDTO.getIcon())
                .amount(expenseDTO.getAmount())
                .date(expenseDTO.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private ExpenseDTO toDTO(Expense expense) {
        return ExpenseDTO.builder()
                .id(expense.getId())
                .name(expense.getName())
                .icon(expense.getIcon())
                .categoryId(expense.getCategory().getId())
                .categoryName(expense.getCategory().getName())
                .amount(expense.getAmount())
                .date(expense.getDate())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }
}