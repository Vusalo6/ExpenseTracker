package com.vusal.ExpenseTracker.controllers;

import com.vusal.ExpenseTracker.Entity.Category;
import com.vusal.ExpenseTracker.Entity.Expense;
import com.vusal.ExpenseTracker.Entity.User;
import com.vusal.ExpenseTracker.dto.ExpenseResponseDtoList;
import com.vusal.ExpenseTracker.dto.ExpenseRequestDto;
import com.vusal.ExpenseTracker.dto.ExpenseUpdateDto;
import com.vusal.ExpenseTracker.enums.Period;
import com.vusal.ExpenseTracker.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.vusal.ExpenseTracker.VariablesForTesting;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest( controllers = ExpenseController.class)
class ExpenseControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    ExpenseService expenseService;

  private static final
  ExpenseResponseDtoList responseDtoList =new ExpenseResponseDtoList();

    @Test
    void createExpense_validRequest_returnsCreated() throws Exception {

        // ARRANGE

        String email = "test@gmail.com";

        ExpenseRequestDto dto = new ExpenseRequestDto();
        dto.setCategoryId(1L);
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setDate(LocalDate.of(2026, 11, 8));
        dto.setDescription("AA");


        // ACT
        mockMvc.perform(
                        post("/expense")
                                .with(jwt().jwt(token -> token.subject(email)))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isCreated());


        // Verify

        ArgumentCaptor<ExpenseRequestDto> captor =
                ArgumentCaptor.forClass(ExpenseRequestDto.class);

        verify(expenseService).createExpense(captor.capture(), eq(email));

        ExpenseRequestDto capturedDto = captor.getValue();

        assertEquals(dto.getCategoryId(), capturedDto.getCategoryId());
        assertEquals(dto.getAmount(), capturedDto.getAmount());
        assertEquals(dto.getDate(), capturedDto.getDate());
        assertEquals(dto.getDescription(), capturedDto.getDescription());
    }

    @Test
    void createExpenseWhenAmountIsZero() throws Exception {
        //Arrange
        ExpenseRequestDto dto = new ExpenseRequestDto();
        String email = "test@gmail.com";
        dto.setAmount(BigDecimal.valueOf(0));
        dto.setDate(LocalDate.of(2026,11,11));
        dto.setDescription("AA");
        dto.setCategoryId(1L);

        //ACT
        mockMvc.perform(post("/expense")
                .with(jwt().jwt(token->token.subject(email)))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        //Verify
        verify(expenseService,never()).createExpense(any(ExpenseRequestDto.class),eq(email));

    }
    @Test
    void getExpense()throws Exception {
        //Arrange
        String email = VariablesForTesting.testEmail;
        Long id =VariablesForTesting.id;
        Category category = new Category();
        User user =new User();
        Expense expense = new Expense();
        expense.setId(1L);
        expense.setCategory(category);
        expense.setUser(user);
        expense.setAmount(BigDecimal.valueOf(100));
        expense.setDate(LocalDate.now());
        expense.setDescription("AA");

        when(expenseService.returnExpenseForUser(id,email)).thenReturn(expense);
        //Act & Assert
        mockMvc.perform(
                get("/expense/{id}",id)
                        .with(jwt().jwt(token->token.subject(email)))
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("AA"))
                .andExpect(jsonPath("$.id").value(1L));


        //Verify
        verify(expenseService).returnExpenseForUser(id,email);
    }
    @Test
    void getAuthenticatedUserExpenses()throws Exception {
        //Arrange
        String email = VariablesForTesting.testEmail;
        ExpenseResponseDtoList dto = new ExpenseResponseDtoList();
        dto.setTotal(BigDecimal.valueOf(100));

        when(expenseService.getExpensesForAuthenticatedUser(email))
                .thenReturn(dto);
        //Act
        mockMvc.perform(get("/expense/me/expenses")
                .with(jwt().jwt(token->token.subject(email)))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)));

        //Asser & Verify
        verify(expenseService).getExpensesForAuthenticatedUser(email);
    }
    @Test
    void putWorksTest ()throws Exception{
        //Arrange
        String email = VariablesForTesting.testEmail;
        Long id =VariablesForTesting.id;
        ExpenseUpdateDto dto = new ExpenseUpdateDto();
        dto.setDescription("AA");
        dto.setAmount(BigDecimal.valueOf(100));
        dto.setDate(LocalDate.now());
        dto.setCategoryId(1L);


        //Act;
        mockMvc.perform(put("/expense/{id}",id)
                .with(jwt().jwt(token->token.subject(email)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))

        )
                .andExpect(status().isOk());




        //Verify & Assert
        ArgumentCaptor<ExpenseUpdateDto> captor = ArgumentCaptor.forClass(ExpenseUpdateDto.class);

        verify(expenseService).updateExpense(
                captor.capture(),
                eq(id),
                eq(email)
                );
        ExpenseUpdateDto capturedDto = captor.getValue();

        assertEquals(dto.getAmount(), capturedDto.getAmount());
        assertEquals(dto.getDate(), capturedDto.getDate());
        assertEquals(dto.getCategoryId(), capturedDto.getCategoryId());
        assertEquals(dto.getDescription(), capturedDto.getDescription());
    }
    @Test
    void putNotWorkingWhenAmountIsZero() throws  Exception{
        //Arrange
        ExpenseUpdateDto dto = new ExpenseUpdateDto();
        Long id = VariablesForTesting.id;
        dto.setAmount(BigDecimal.valueOf(0));
        dto.setDescription("AA");
        dto.setDate(LocalDate.now());
        dto.setCategoryId(1L);
        String email =VariablesForTesting.testEmail;

        //Act
        mockMvc.perform(put("/expense/{id}",id)
                        .with(jwt().jwt(token->token.subject(email)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isBadRequest());
        //Assert & Verify
        verify(expenseService,never()).updateExpense(any(ExpenseUpdateDto.class),eq(id),eq(email));

    }
    @Test
    void successfullyDelete()throws Exception{
        //Arrange
        Long id = VariablesForTesting.id;
        String email =VariablesForTesting.testEmail;

        //Act
        mockMvc.perform(delete("/expense/{id}",id)
                        .with(jwt().jwt(token->token.subject(email))))
                .andExpect(status().isNoContent());
        //Assert
        verify(expenseService).deleteExpense(id,email);

    }
   @Test
    void getExpenses_ByCategoryIdAndDate_returnsExpenses() throws Exception{
        //Arrange
       String email= VariablesForTesting.testEmail;
        Long categoryId = VariablesForTesting.id;
        LocalDate date= LocalDate.now();

        responseDtoList.setTotal(BigDecimal.valueOf(100));
        when(expenseService.findByUserAndCategoryAndDate(email,categoryId,date)).thenReturn(responseDtoList);
       //Act
       mockMvc.perform(get("/expense/me/expenses")
               .with(jwt().jwt(token->token.subject(email)))
               .param("categoryId",String.valueOf(1L))
               .param("date",String.valueOf(date))
       )
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)));

       //Asssert
       verify(expenseService).
               findByUserAndCategoryAndDate(email,1L,date);

       verify(expenseService, never())
               .findByUserAndCategory(eq(email), eq(categoryId));
   }
   @Test
    void getExpenses_ByCategoryIdAndPeriod_returnsExpenses() throws Exception {
        //Arrange
       Long categoryId = VariablesForTesting.id;
       String email = VariablesForTesting.testEmail;
       Period period= Period.THIS_WEEK;
       responseDtoList.setTotal(BigDecimal.valueOf(100));

       when(expenseService.findByUserAndCategoryAndPeriod(email,categoryId,period))
               .thenReturn(responseDtoList);
       //Act
       mockMvc.perform(get("/expense/me/expenses")
               .with(jwt().jwt(token->token.subject(email)))
                       .param("categoryId",String.valueOf(categoryId))
                       .param("period",String.valueOf(period))
               )
               .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)))
               .andExpect(status().isOk());


       //Assert
       verify(expenseService).findByUserAndCategoryAndPeriod(email,categoryId,period);
       verify(expenseService,never()).findByUserAndCategory(eq(email),eq(categoryId));
   }
   @Test
    void getExpenses_ByCategoryIdAndUser_returnsExpenses() throws Exception{
        //Arrange
       Long categoryId =VariablesForTesting.id;
       String email=VariablesForTesting.testEmail;
       responseDtoList.setTotal(BigDecimal.valueOf(100));

       when(expenseService.findByUserAndCategory(email,categoryId))
               .thenReturn(responseDtoList);
       //Act
       mockMvc.perform(get("/expense/me/expenses")
               .with(jwt().jwt(token->token.subject(email)))
               .param("categoryId",String.valueOf(categoryId))
       )
               .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)))
               .andExpect(status().isOk());
       //Assert
       verify(expenseService).findByUserAndCategory(email,categoryId);


   }
    @Test
    void getExpenses_ByDateAndUser_returnsExpenses() throws Exception{
        //Arrange
        LocalDate date =LocalDate.now();
        String email=VariablesForTesting.testEmail;
        responseDtoList.setTotal(BigDecimal.valueOf(100));

        when(expenseService.findByUserAndDate(email,date))
                .thenReturn(responseDtoList);
        //Act
        mockMvc.perform(get("/expense/me/expenses")
                        .with(jwt().jwt(token->token.subject(email)))
                        .param("date",String.valueOf(date))
                )
                .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)))
                .andExpect(status().isOk());

        verify(expenseService).findByUserAndDate(email,date);
    }
    @Test
    void getExpenses_ByPeriodAndUser_returnsExpenses() throws Exception{
        //Arrange
        Period period=Period.THIS_WEEK;
        String email=VariablesForTesting.testEmail;
        responseDtoList.setTotal(BigDecimal.valueOf(100));

        when(expenseService.getByUserAndPeriod(email,period))
                .thenReturn(responseDtoList);
        //Act
        mockMvc.perform(get("/expense/me/expenses")
                        .with(jwt().jwt(token->token.subject(email)))
                        .param("period",String.valueOf(period))
                )
                .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100)))
                .andExpect(status().isOk());

        //Verify
        verify(expenseService).getByUserAndPeriod(email,period);


    }
    @Test
    void getExpenses_ByUser() throws Exception{
        //Arramge
        String email = VariablesForTesting.testEmail;
        responseDtoList.setTotal(BigDecimal.valueOf(100));
        when(expenseService
                .getExpensesForAuthenticatedUser(email))
                .thenReturn(responseDtoList);

        //Act
        mockMvc.perform(get("/expense/me/expenses")
                .with(jwt()
                .jwt(token->token.subject(email))))
                .andExpect(jsonPath("$.total").value(BigDecimal.valueOf(100))
                )
                .andExpect(status().isOk());

        //Verify
        verify(expenseService).getExpensesForAuthenticatedUser(email);


    }
    @Test
    void getExpenses_ByPeriodAndDate_throwsException()throws Exception{
        //Arrange
        LocalDate date= LocalDate.now();
        String email = VariablesForTesting.testEmail;
        Period period = Period.THIS_WEEK;


        //Act
        mockMvc.perform(get("/expense/me/expenses")
                .with(jwt().jwt(token->token.subject(email)))
                        .param("date",String.valueOf(date))
                        .param("period",period.name()))
                .andExpect(status().isBadRequest());

        //Assert
        verifyNoInteractions(expenseService);

    }



}

