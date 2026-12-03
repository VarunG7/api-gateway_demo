package com.microserrvices.book.service;

import com.microserrvices.book.model.Book;
import com.microserrvices.book.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void addBook_assignsIdAndAvailableCopiesWhenUnset() {
        Book book = new Book(null, "Effective Java", "Joshua Bloch", "978-0134685991", 0, 4);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book saved = bookService.addBook(book);

        assertThat(saved.getId()).isNotBlank();
        assertThat(saved.getAvailableCopies()).isEqualTo(4);
    }

    @Test
    void decrementCopies_decreasesAvailableCopiesWhenInStock() {
        Book book = new Book("b101", "Clean Code", "Robert C. Martin", "978-0132350884", 2, 5);
        when(bookRepository.findById("b101")).thenReturn(Optional.of(book));

        boolean result = bookService.decrementCopies("b101");

        assertThat(result).isTrue();
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        verify(bookRepository).save(book);
    }

    @Test
    void decrementCopies_returnsFalseWhenOutOfStock() {
        Book book = new Book("b101", "Clean Code", "Robert C. Martin", "978-0132350884", 0, 5);
        when(bookRepository.findById("b101")).thenReturn(Optional.of(book));

        boolean result = bookService.decrementCopies("b101");

        assertThat(result).isFalse();
        verify(bookRepository, never()).save(any());
    }

    @Test
    void incrementCopies_increasesAvailableCopiesUpToTotal() {
        Book book = new Book("b101", "Clean Code", "Robert C. Martin", "978-0132350884", 4, 5);
        when(bookRepository.findById("b101")).thenReturn(Optional.of(book));

        boolean result = bookService.incrementCopies("b101");

        assertThat(result).isTrue();
        assertThat(book.getAvailableCopies()).isEqualTo(5);
        verify(bookRepository).save(book);
    }
}
