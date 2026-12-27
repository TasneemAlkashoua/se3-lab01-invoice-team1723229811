package com.example.demo.service;

import com.example.demo.exception.BookNotFoundException;
import com.example.demo.exception.InvalidBookException;
import com.example.demo.model.Book;
import com.example.demo.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    public Book addBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new InvalidBookException("عنوان الكتاب مطلوب ولا يمكن أن يكون فارغاً");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new InvalidBookException("اسم المؤلف مطلوب ولا يمكن أن يكون فارغاً");
        }
        book.setId(null);
        return repository.save(book);
    }

    public void deleteBook(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new BookNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
