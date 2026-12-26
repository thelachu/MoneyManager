package com.lachu.backend.controller;

import com.lachu.backend.dto.FilterDTO;
import com.lachu.backend.service.ExpenseService;
import com.lachu.backend.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/filter")
@RequiredArgsConstructor
public class FilterController {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filter) {
        LocalDate startDate = filter.getStartDate() != null
                ? filter.getStartDate() : LocalDate.of(1970, 1, 1);
        LocalDate endDate = filter.getEndDate() != null
                ? filter.getEndDate() : LocalDate.of(9999, 12, 31);
        String keyword = filter.getKeyword() != null ? filter.getKeyword() : "";

        if ("income".equalsIgnoreCase(filter.getType())) {
            return ResponseEntity.ok(incomeService.filterIncomes(startDate, endDate, keyword));
        }
        if ("expense".equalsIgnoreCase(filter.getType())) {
            return ResponseEntity.ok(expenseService.filterExpenses(startDate, endDate, keyword));
        }
        return ResponseEntity.badRequest().body("Type must be 'income' or 'expense'");
    }
}