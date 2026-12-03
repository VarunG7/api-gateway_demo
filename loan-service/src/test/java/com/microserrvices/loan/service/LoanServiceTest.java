package com.microserrvices.loan.service;

import com.microserrvices.loan.model.Loan;
import com.microserrvices.loan.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void issueLoan_createsIssuedLoanWithFourteenDayDueDate() {
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Loan loan = loanService.issueLoan("b101", "m201");

        assertThat(loan.getLoanId()).isNotBlank();
        assertThat(loan.getStatus()).isEqualTo("ISSUED");
        assertThat(loan.getDueDate()).isEqualTo(loan.getIssueDate().plusDays(14));
        assertThat(loan.getFineAmount()).isZero();
    }

    @Test
    void returnLoan_calculatesOverdueFineWhenReturnedLate() {
        LocalDate dueDate = LocalDate.now().minusDays(3);
        Loan overdue = new Loan("l1", "b101", "m201", dueDate.minusDays(14), dueDate, null, "ISSUED", 0.0);
        when(loanRepository.findById("l1")).thenReturn(Optional.of(overdue));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Loan> returned = loanService.returnLoan("l1");

        assertThat(returned).isPresent();
        assertThat(returned.get().getStatus()).isEqualTo("RETURNED");
        assertThat(returned.get().getFineAmount()).isEqualTo(6.0);
    }

    @Test
    void returnLoan_isIdempotentWhenAlreadyReturned() {
        Loan alreadyReturned = new Loan("l2", "b101", "m201", LocalDate.now().minusDays(10),
                LocalDate.now().plusDays(4), LocalDate.now().minusDays(1), "RETURNED", 0.0);
        when(loanRepository.findById("l2")).thenReturn(Optional.of(alreadyReturned));

        Optional<Loan> result = loanService.returnLoan("l2");

        assertThat(result).isPresent();
        assertThat(result.get().getStatus()).isEqualTo("RETURNED");
        verify(loanRepository, never()).save(any());
    }
}
