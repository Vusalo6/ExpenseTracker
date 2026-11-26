package com.vusal.ExpenseTracker.service;
import com.vusal.ExpenseTracker.Entity.Category;
import com.vusal.ExpenseTracker.Entity.Expense;
import com.vusal.ExpenseTracker.Entity.User;
import com.vusal.ExpenseTracker.dto.ExpenseResponseDtoList;
import com.vusal.ExpenseTracker.dto.ExpenseRequestDto;
import com.vusal.ExpenseTracker.dto.ExpenseResponseDto;
import com.vusal.ExpenseTracker.dto.ExpenseUpdateDto;
import com.vusal.ExpenseTracker.enums.Period;
import com.vusal.ExpenseTracker.exception.ResourceNotFoundException;
import com.vusal.ExpenseTracker.record.DateRange;
import com.vusal.ExpenseTracker.repos.CategoryRepo;
import com.vusal.ExpenseTracker.repos.ExpenseRepo;
import com.vusal.ExpenseTracker.repos.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExpenseService {
    private final ExpenseRepo expenseRepo;
    private final UserRepo userRepo;
    private final CategoryRepo categoryRepo;


    public ExpenseService(ExpenseRepo expenseRepo, UserRepo userRepo, CategoryRepo categoryRepo) {
        this.expenseRepo = expenseRepo;
        this.userRepo = userRepo;
        this.categoryRepo = categoryRepo;
    }

    public BigDecimal getTotal(List<Expense> expenses) {
        BigDecimal total = BigDecimal.ZERO;

        for (Expense e : expenses) {
            total = total.add(e.getAmount());
        }
        return total;
    }

    public ExpenseResponseDtoList getExpensesForAuthenticatedUser(String email) {

        User user = userRepo.findUserByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with email: " + email
                ));

        List<Expense> expenses = expenseRepo.findByUser(user);

        List<ExpenseResponseDto> responseDtos = expenses.stream()
                .map(e -> new ExpenseResponseDto(
                        e.getAmount(),
                        e.getCategory().getName(),
                        e.getDescription(),
                        e.getDate(),
                        e.getId()
                ))
                .toList();

        BigDecimal total = getTotal(expenses);

        return new ExpenseResponseDtoList(responseDtos, total);
    }

    public Expense returnExpenseForUser(Long id, String email) {
        return expenseRepo.findByIdAndUser_Email(id, email).orElseThrow(() -> new ResourceNotFoundException("Expense not found "));

    }

    @Transactional
    public void createExpense(ExpenseRequestDto expense, String email) {
        User user = userRepo.findUserByEmail(email).orElseThrow(() -> new ResourceNotFoundException("The user with this email doesnt exist"));
        Expense newExpense = new Expense();
        newExpense.setUser(
                user
        );
        Category category = findCategoryById(expense.getCategoryId());

        newExpense.setCategory(category);

        newExpense
                .setDescription(expense.getDescription());
        newExpense.
                setDate(expense.getDate());
        newExpense
                .setAmount(expense.getAmount());

        expenseRepo.save(newExpense);
    }

    @Transactional
    public void updateExpense(ExpenseUpdateDto expense, Long id, String email) {
        Expense existingExpense = expenseRepo
                .findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Expense doesnt exist for update"));
        existingExpense
                .setCategory(findCategoryById(expense.getCategoryId()));
        existingExpense
                .setAmount(expense.getAmount());
        existingExpense
                .setDescription(expense.getDescription());
        existingExpense
                .setDate(expense.getDate());
        expenseRepo
                .save(existingExpense);
    }

    @Transactional
    public void deleteExpense(Long id, String email) {
        Expense expense = expenseRepo.
                findByIdAndUser_Email(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));
        expenseRepo.delete(expense);
    }

    public ExpenseResponseDtoList findByUserAndCategory(String email, Long categoryId) {

        User user = userRepo.findUserByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User doesnt exist"));

        Category category = findCategoryById(categoryId);

        List<Expense> expenses =
                expenseRepo.findByUserAndCategory(user, category);

        return returnExpenseResponseDtoList(expenses);


    }

    public ExpenseResponseDtoList findByUserAndDate(String email, LocalDate date) {
        User user = userRepo
                .findUserByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User doesnt exist"));
        List<Expense> expenses = expenseRepo.findByUserAndDate(user, date);


        return returnExpenseResponseDtoList(expenses);

    }

    public ExpenseResponseDtoList getByUserAndPeriod(String email, Period period) {
        User user = userRepo
                .findUserByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User doesnt exists"));
        DateRange range = calculateDateRange(period);
        LocalDate startDate = range.startDate();
        LocalDate endDate = range.endDate();


       List<Expense>expenses = expenseRepo.findByUserAndDateBetween(user,startDate,endDate);
       return returnExpenseResponseDtoList(expenses);


    }
    public ExpenseResponseDtoList findByUserAndCategoryAndPeriod(String email,Long categoryId,Period period){
        User user = userRepo.
                findUserByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("User doesnt exist"));
        Category category = findCategoryById(categoryId);
        DateRange range = calculateDateRange(period);
        LocalDate startDate = range.startDate();
        LocalDate endDate = range.endDate();
      List<Expense> expenses =  expenseRepo.findByUserAndCategoryAndDateBetween(user,category,startDate,endDate);
      return returnExpenseResponseDtoList(expenses);


    }

    private ExpenseResponseDtoList returnExpenseResponseDtoList(List<Expense> expenses) {
        BigDecimal total = BigDecimal.ZERO;
        List<ExpenseResponseDto> responseDtoList = new ArrayList<>();
        for (Expense e : expenses) {
            ExpenseResponseDto responseDto = new ExpenseResponseDto();
            responseDto.setAmount(e.getAmount());
            responseDto.setDate(e.getDate());
            responseDto.setCategoryName(e.getCategory().getName());
            responseDto.setId(e.getId());
            responseDto.setDescription(e.getDescription());
            total = total.add(e.getAmount());
            responseDtoList.add(responseDto);

        }
        return new ExpenseResponseDtoList(responseDtoList, total);
    }

    public ExpenseResponseDtoList findByUserAndCategoryAndDate(String email, Long categoryId, LocalDate date) {
        User user = userRepo.findUserByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = findCategoryById(categoryId);
        List<Expense> expenses = expenseRepo.findByUserAndCategoryAndDate(user, category, date);
       return returnExpenseResponseDtoList(expenses);

    }

    public Category findCategoryById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return categoryRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category Doesnt exist"));
    }


    private DateRange calculateDateRange(Period period) {

        LocalDate today = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;

        return switch (period) {
            case THIS_WEEK -> {
                startDate = today.with(
                        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                endDate = today;
                yield  new DateRange(startDate,endDate);
            }


            case LAST_WEEK -> {
                LocalDate thisWeekStart = today.with(
                        TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

                startDate = thisWeekStart.minusWeeks(1);
                endDate = thisWeekStart.minusDays(1);
                yield  new DateRange(startDate,endDate);
            }

            case THIS_MONTH -> {
                startDate = today.withDayOfMonth(1);
                endDate = today;
                yield  new DateRange(startDate,endDate);
            }

            case LAST_MONTH -> {
                LocalDate lastMonth = today.minusMonths(1);

                startDate = lastMonth.withDayOfMonth(1);
                endDate = lastMonth.with(
                        TemporalAdjusters.lastDayOfMonth());
                yield  new DateRange(startDate,endDate);
            }
        };
    }
}
