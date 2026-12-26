package com.lachu.backend.service;

import com.lachu.backend.dto.ExpenseDTO;
import com.lachu.backend.dto.IncomeDTO;
import com.lachu.backend.dto.RecentTransactionDTO;
import com.lachu.backend.entity.Profile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final IncomeService incomeService;
    private final ExpenseService expenseService;
    private final ProfileService profileService;

    public Map<String, Object> getDashboardData() {
        Profile profile = profileService.getCurrentProfile();
        List<IncomeDTO> latestIncomes = incomeService.getLatestIncomesForCurrentUser();
        List<ExpenseDTO> latestExpenses = expenseService.getLatestExpensesForCurrentUser();

        List<RecentTransactionDTO> recentTransactions = Stream.concat(
                latestIncomes.stream().map(income -> RecentTransactionDTO.builder()
                        .id(income.getId())
                        .profileId(profile.getId())
                        .icon(income.getIcon())
                        .name(income.getName())
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .createdAt(income.getCreatedAt())
                        .updatedAt(income.getUpdatedAt())
                        .type("income")
                        .build()),
                latestExpenses.stream().map(expense -> RecentTransactionDTO.builder()
                        .id(expense.getId())
                        .profileId(profile.getId())
                        .icon(expense.getIcon())
                        .name(expense.getName())
                        .amount(expense.getAmount())
                        .date(expense.getDate())
                        .createdAt(expense.getCreatedAt())
                        .updatedAt(expense.getUpdatedAt())
                        .type("expense")
                        .build())
        ).sorted(Comparator
                .comparing(RecentTransactionDTO::getDate,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(RecentTransactionDTO::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder()))
        ).toList();

        BigDecimal totalIncome = incomeService.getTotalIncomesForCurrentUser();
        BigDecimal totalExpense = expenseService.getTotalExpensesForCurrentUser();

        Map<String, Object> returnValue = new LinkedHashMap<>();
        returnValue.put("totalBalance", totalIncome.subtract(totalExpense));
        returnValue.put("totalIncome", totalIncome);
        returnValue.put("totalExpense", totalExpense);
        returnValue.put("recent5Incomes", latestIncomes);
        returnValue.put("recent5Expenses", latestExpenses);
        returnValue.put("recentTransactions", recentTransactions);
        return returnValue;
    }
}