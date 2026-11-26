package com.vusal.ExpenseTracker.controllers;

import com.vusal.ExpenseTracker.Entity.Expense;
import com.vusal.ExpenseTracker.dto.ExpenseResponseDtoList;
import com.vusal.ExpenseTracker.dto.ExpenseRequestDto;
import com.vusal.ExpenseTracker.dto.ExpenseResponseDto;
import com.vusal.ExpenseTracker.dto.ExpenseUpdateDto;
import com.vusal.ExpenseTracker.enums.Period;
import com.vusal.ExpenseTracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/expense")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;

    }
    @GetMapping("/{id}")
    public ExpenseResponseDto getExpense(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){
       Expense expense = expenseService.returnExpenseForUser(id,jwt.getSubject());

        return new ExpenseResponseDto(
                expense.getAmount(),
                expense.getCategory().getName(),
                expense.getDescription(),
                expense.getDate(),
                expense.getId());
    }

    @GetMapping("/me/expenses")
    public ExpenseResponseDtoList getExpenses(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false)Period period,
            @RequestParam(required = false) LocalDate date){


       if (period!=null && date!=null){
           throw new IllegalArgumentException("Date and period cannot be used together");
       }

       else if ( date!=null &&categoryId!=null) {
           return expenseService.
                   findByUserAndCategoryAndDate(jwt.getSubject(),categoryId,date);
       }

       else if ( categoryId!=null && period != null) {
           return expenseService.
                   findByUserAndCategoryAndPeriod(jwt.getSubject(), categoryId,period);

       }

       else if ( categoryId!= null) {
           return expenseService
                   .findByUserAndCategory
                           (jwt.getSubject(),categoryId);
       }

       else if (date!=null ){
           return expenseService.
                   findByUserAndDate(jwt.getSubject(), date);
       }

         else if ( period!=null){
          return expenseService.
                  getByUserAndPeriod(jwt.getSubject(),period);
       }

        return  expenseService.getExpensesForAuthenticatedUser(jwt.getSubject());


    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createExpense(
            @RequestBody
            @Valid
            ExpenseRequestDto expenseRequestDto,
            @AuthenticationPrincipal Jwt jwt) {
       expenseService.createExpense(expenseRequestDto,jwt.getSubject());
    }
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public void updateExpense(@Valid @RequestBody ExpenseUpdateDto expense, @PathVariable Long id,@AuthenticationPrincipal Jwt jwt){
        expenseService.updateExpense(expense, id,jwt.getSubject());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id,@AuthenticationPrincipal Jwt jwt){
        expenseService.deleteExpense(id,jwt.getSubject());
    }



    }






