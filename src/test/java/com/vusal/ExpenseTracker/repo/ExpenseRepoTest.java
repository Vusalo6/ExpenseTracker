package com.vusal.ExpenseTracker.repo;


import com.vusal.ExpenseTracker.Entity.Category;
import com.vusal.ExpenseTracker.Entity.Expense;
import com.vusal.ExpenseTracker.Entity.User;
import static org.junit.jupiter.api.Assertions.*;

import com.vusal.ExpenseTracker.VariablesForTesting;
import com.vusal.ExpenseTracker.repos.CategoryRepo;
import com.vusal.ExpenseTracker.repos.ExpenseRepo;
import com.vusal.ExpenseTracker.repos.UserRepo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@DataJpaTest
public class ExpenseRepoTest {
    @Autowired
    ExpenseRepo expenseRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    CategoryRepo categoryRepo;

    @PersistenceContext
    EntityManager entityManager;


    @Test
    void findByUserAndDateBetween_returnsCorrectExpenses(){
        //Arrange
        List<Expense> expenses = new ArrayList<>();
        List<Expense> expenses1 =new ArrayList<>();

        User userA = new User();
        userA.setExpenses(expenses);

        User userB =new User();
        userB.setExpenses(expenses1);

        userA =   userRepo.save(userA);
        userB =  userRepo.save(userB);


        Expense expense1= new Expense();
        expense1.setAmount(BigDecimal.valueOf(100));
        expense1.setDate(LocalDate.of(2026,11,10));
        expense1.setUser(userA);
        expenses.add(expense1);

        Expense expense2 = new Expense();
        expense2.setAmount(BigDecimal.valueOf(200));
        expense2.setDate(LocalDate.of(2026,11,12));
        expense2.setUser(userA);
        expenses.add(expense2);

        Expense expense3 = new Expense();
        expense3.setAmount(BigDecimal.valueOf(300));
        expense3.setDate(LocalDate.of(2026,11,15));
        expense3.setUser(userA);
        expenses.add(expense3);

        Expense expense4 = new Expense();
        expense4.setAmount(BigDecimal.valueOf(400));
        expense4.setDate(LocalDate.of(2026,11,9));
        expense4.setUser(userA);
        expenses.add(expense4);

        Expense expense5 = new Expense();
        expense5.setAmount(BigDecimal.valueOf(500));
        expense5.setDate(LocalDate.of(2026,11,16));
        expense5.setUser(userA);
        expenses.add(expense5);

        Expense expense6 = new Expense();
        expense6.setAmount(BigDecimal.valueOf(600));
        expense6.setDate(LocalDate.of(2026,11,12));
        expense6.setUser(userB);
        expenses1.add(expense6);


        expenseRepo.saveAll(expenses);
        expenseRepo.saveAll(expenses1);


        LocalDate fromDate = LocalDate.of(2026,11,10);
        LocalDate toDate = LocalDate.of(2026,11,15);

        final User finalUser =userA;


        entityManager.flush();
        entityManager.clear();



        //Act
        List<Expense> result = expenseRepo.findByUserAndDateBetween(
                userA,
                LocalDate.of(2026, 11, 10),
                LocalDate.of(2026, 11, 15)
        );
        BigDecimal total = BigDecimal.ZERO;

        for (Expense e:result){
            total = total.add(e.getAmount());
        }
        assertEquals(3,result.size());
        assertEquals(
                0,
                BigDecimal.valueOf(600).compareTo(total)
        );
        assertTrue(result.stream()
                .allMatch(e -> e.getUser().getId().equals(finalUser.getId())));

        assertTrue(result.stream()
                .allMatch(e ->
                        !e.getDate().isBefore(fromDate) &&
                                !e.getDate().isAfter(toDate)
                ));



    }

    @Test
    void find_ByUser_And_Category(){

        //Arrange
        List<Expense> expenses = new ArrayList<>();

        User userA = new User();
        Category categoryA = new Category();
        categoryA.setName("Food");

        Category savedCategory = categoryRepo.save(categoryA);
        User savedUser = userRepo.save(userA);



        Expense expense =new Expense();
        expense.setUser(savedUser);
        expense.setCategory(savedCategory);
        expense.setAmount(BigDecimal.valueOf(200));
        expenses.add(expense);

        Expense expense1 = new Expense();
        expense1.setCategory(savedCategory);
        expense1.setUser(savedUser);
        expense1.setAmount(BigDecimal.valueOf(100));
        expenses.add(expense1);
        expenseRepo.saveAll(expenses);

        userA = userRepo.save(userA);
        final User finaluser = userA;


        //Act
        List<Expense> result = expenseRepo.findByUserAndCategory(userA,categoryA);
        //Assert
        assertEquals(2, result.size());
        assertTrue(result.stream()
                .allMatch(e -> e.getUser().getId().equals(finaluser.getId())));
        assertTrue(result.stream()
                .allMatch(e -> e.getCategory().getName().equals(categoryA.getName())));


    }
    @Test
    void findByIdAndUserEmail_returnsOnlyExpensesBelongingToUser() {

        // Arrange

        User userA = new User();
        userA.setEmail("a@gmail.com");

        User userB = new User();
        userB.setEmail("b@gmail.com");

        userA = userRepo.saveAndFlush(userA);
        userRepo.saveAndFlush(userB);

        Expense expenseA = new Expense();
        expenseA.setAmount(BigDecimal.valueOf(100));
        expenseA.setDate(LocalDate.now());
        expenseA.setDescription("Lunch");
        expenseA.setUser(userA);

        expenseA = expenseRepo.saveAndFlush(expenseA);

        entityManager.flush();
        entityManager.clear();

        // Act

        Optional<Expense> correctUserResult =
                expenseRepo.findByIdAndUser_Email(
                        expenseA.getId(),
                        "a@gmail.com"
                );

        Optional<Expense> wrongUserResult =
                expenseRepo.findByIdAndUser_Email(
                        expenseA.getId(),
                        "b@gmail.com"
                );

        // ASSERT

        assertTrue(correctUserResult.isPresent());

        assertEquals(
                expenseA.getId(),
                correctUserResult.get().getId()
        );

        assertEquals(
                "a@gmail.com",
                correctUserResult.get().getUser().getEmail()
        );

        assertTrue(wrongUserResult.isEmpty());
    }

    @Test
    void findByUser_returnsUserExpenses(){
        //Arrange
        List<Expense> expenses = new ArrayList<>();
        User user = new User();
        user.setEmail(VariablesForTesting.testEmail);
        user.setName("Dean");
        user.setSurname("Winchester");

        user = userRepo.saveAndFlush(user);

        Expense expense = new Expense();
         expense.setUser(user);
         expense.setAmount(BigDecimal.valueOf(100));
         expenses.add(expense);

          expenseRepo.saveAllAndFlush(expenses);


        //Act
        List<Expense> returned= expenseRepo.findByUser(user);

        //Assert
        assertEquals(1,returned.size());
        assertEquals(expense.getId(),returned.getFirst().getId());
        assertEquals(user.getId(),returned.getFirst().getUser().getId());


     }
    @Test
    void findByUserAndDate_returnsExpensesForExactDate() {

        // Arrange
        User userA = new User();
        User userB = new User();

        userA.setEmail("abc@gmail.com");
        userB.setEmail("xyz@gmail.com");
        userRepo.saveAndFlush(userA);
        userRepo.saveAndFlush(userB);

        Category food = new Category();
        food.setName("Food");
        categoryRepo.saveAndFlush(food);

        LocalDate targetDate = LocalDate.of(2026, 11, 12);

        Expense expense1 = new Expense();
        expense1.setUser(userA);
        expense1.setCategory(food);
        expense1.setDate(targetDate);
        expense1.setAmount(BigDecimal.valueOf(100));


        Expense expense2 = new Expense();
        expense2.setUser(userA);
        expense2.setCategory(food);
        expense2.setDate(LocalDate.of(2026,11,13));
        expense2.setAmount(BigDecimal.valueOf(200));


        Expense expense3 = new Expense();
        expense3.setUser(userB);
        expense3.setDate(targetDate);
        expense3.setCategory(food);
        expense3.setAmount(BigDecimal.valueOf(300));


        expenseRepo.saveAllAndFlush(List.of(expense1, expense2, expense3));

        // Act
        List<Expense> result = expenseRepo.findByUserAndDate(userA, targetDate);

        // Assert
        assertEquals(1, result.size());
        assertEquals(0, BigDecimal.valueOf(100).compareTo(result.getFirst().getAmount()));
        assertEquals(targetDate, result.getFirst().getDate());
        assertEquals(userA.getId(), result.getFirst().getUser().getId());
    }
    @Test
    void findByUserAndCategoryAndDate_returnsCorrectExpenses() {

        // Arrange
        User userA = new User();
        userA.setEmail("a@gmail.com");
        userA = userRepo.saveAndFlush(userA);

        User userB = new User();
        userB.setEmail("b@gmail.com");
        userB = userRepo.saveAndFlush(userB);

        Category food = new Category();
        food.setName("Food");
        food = categoryRepo.saveAndFlush(food);

        Category transport = new Category();
        transport.setName("Transport");
        transport = categoryRepo.saveAndFlush(transport);

        LocalDate targetDate = LocalDate.of(2026, 11, 12);

        Expense expense1 = new Expense();
        expense1.setUser(userA);
        expense1.setCategory(food);
        expense1.setDate(targetDate);
        expense1.setAmount(BigDecimal.valueOf(100));

        Expense expense2 = new Expense();
        expense2.setUser(userA);
        expense2.setCategory(food);
        expense2.setDate(LocalDate.of(2026, 11, 13));
        expense2.setAmount(BigDecimal.valueOf(200));

        Expense expense3 = new Expense();
        expense3.setUser(userA);
        expense3.setCategory(transport);
        expense3.setDate(targetDate);
        expense3.setAmount(BigDecimal.valueOf(300));

        Expense expense4 = new Expense();
        expense4.setUser(userB);
        expense4.setCategory(food);
        expense4.setDate(targetDate);
        expense4.setAmount(BigDecimal.valueOf(400));

        expenseRepo.saveAllAndFlush(
                List.of(expense1, expense2, expense3, expense4)
        );

        entityManager.clear();

        // Act
        List<Expense> result =
                expenseRepo.findByUserAndCategoryAndDate(
                        userA, food, targetDate
                );

        // Assert
        assertEquals(1, result.size());

        assertEquals(
                0,
                BigDecimal.valueOf(100).compareTo(result.getFirst().getAmount())
        );

        assertEquals(userA.getId(), result.getFirst().getUser().getId());
        assertEquals(food.getId(), result.getFirst().getCategory().getId());
        assertEquals(targetDate, result.getFirst().getDate());
    }

    @Test
    void findByUserAndCategoryAndDateBetween_returnsCorrectExpenses() {

        // Arrange
        User userA = new User();
        userA.setEmail("a@gmail.com");
        userA = userRepo.saveAndFlush(userA);

        User userB = new User();
        userB.setEmail("b@gmail.com");
        userB = userRepo.saveAndFlush(userB);

        Category food = new Category();
        food.setName("Food");
        food = categoryRepo.saveAndFlush(food);

        Category transport = new Category();
        transport.setName("Transport");
        transport = categoryRepo.saveAndFlush(transport);

        LocalDate fromDate = LocalDate.of(2026, 11, 10);
        LocalDate toDate = LocalDate.of(2026, 11, 15);

        Expense expense1 = new Expense();
        expense1.setUser(userA);
        expense1.setCategory(food);
        expense1.setDate(LocalDate.of(2026, 11, 10));
        expense1.setAmount(BigDecimal.valueOf(100));

        Expense expense2 = new Expense();
        expense2.setUser(userA);
        expense2.setCategory(food);
        expense2.setDate(LocalDate.of(2026, 11, 15));
        expense2.setAmount(BigDecimal.valueOf(200));

        Expense expense3 = new Expense();
        expense3.setUser(userA);
        expense3.setCategory(food);
        expense3.setDate(LocalDate.of(2026, 11, 9));
        expense3.setAmount(BigDecimal.valueOf(300));

        Expense expense4 = new Expense();
        expense4.setUser(userA);
        expense4.setCategory(food);
        expense4.setDate(LocalDate.of(2026, 11, 16));
        expense4.setAmount(BigDecimal.valueOf(400));

        Expense expense5 = new Expense();
        expense5.setUser(userA);
        expense5.setCategory(transport);
        expense5.setDate(LocalDate.of(2026, 11, 12));
        expense5.setAmount(BigDecimal.valueOf(500));

        Expense expense6 = new Expense();
        expense6.setUser(userB);
        expense6.setCategory(food);
        expense6.setDate(LocalDate.of(2026, 11, 12));
        expense6.setAmount(BigDecimal.valueOf(600));

        expenseRepo.saveAllAndFlush(
                List.of(expense1, expense2, expense3,
                        expense4, expense5, expense6)
        );

        entityManager.clear();

        // Act
        List<Expense> result =
                expenseRepo.findByUserAndCategoryAndDateBetween(
                        userA, food, fromDate, toDate
                );

        // Assert
        assertEquals(2, result.size());

        User finalUserA = userA;
        assertTrue(result.stream()
                .allMatch(e -> e.getUser().getId().equals(finalUserA.getId())));

        Category finalFood = food;
        assertTrue(result.stream()
                .allMatch(e -> e.getCategory().getId().equals(finalFood.getId())));

        assertTrue(result.stream()
                .allMatch(e ->
                        !e.getDate().isBefore(fromDate) &&
                                !e.getDate().isAfter(toDate)
                ));
    }




}
