package com.example.ss13baitapdaugio.service;

import com.example.ss13baitapdaugio.dto.BookDTO;
import com.example.ss13baitapdaugio.entity.Book;
import com.example.ss13baitapdaugio.exception.BookNotFoundException;
import com.example.ss13baitapdaugio.repository.BookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookDTO> getAllBooks() {
        log.debug("Getting all books");
        List<Book> books = bookRepository.findAll();
        log.info("Found {} books", books.size());
        return books.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    public BookDTO getBookById(Long id) {
        log.debug("Finding book by id: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));
        log.info("Found book: {}", book.getTitle());
        return convertToDTO(book);
    }

    @Transactional
    public BookDTO createBook(BookDTO bookDTO) {
        log.debug("Creating new book: {}", bookDTO.getTitle());
        Book book = convertToEntity(bookDTO);
        Book savedBook = bookRepository.save(book);
        log.info("Book created successfully with id: {}", savedBook.getId());
        return convertToDTO(savedBook);
    }

    @Transactional
    public BookDTO updateBook(Long id, BookDTO bookDTO) {
        log.debug("Updating book id: {}", id);
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));

        existingBook.setTitle(bookDTO.getTitle());
        existingBook.setAuthor(bookDTO.getAuthor());
        existingBook.setCategory(bookDTO.getCategory());
        existingBook.setQuantity(bookDTO.getQuantity());

        Book updatedBook = bookRepository.save(existingBook);
        log.info("Book updated successfully: {}", updatedBook.getTitle());
        return convertToDTO(updatedBook);
    }

    @Transactional
    public BookDTO patchBook(Long id, BookDTO bookDTO) {
        log.debug("Patching book id: {}", id);
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + id));

        if (bookDTO.getTitle() != null) existingBook.setTitle(bookDTO.getTitle());
        if (bookDTO.getAuthor() != null) existingBook.setAuthor(bookDTO.getAuthor());
        if (bookDTO.getCategory() != null) existingBook.setCategory(bookDTO.getCategory());
        if (bookDTO.getQuantity() != null) existingBook.setQuantity(bookDTO.getQuantity());

        Book updatedBook = bookRepository.save(existingBook);
        log.info("Book patched successfully: {}", updatedBook.getTitle());
        return convertToDTO(updatedBook);
    }

    @Transactional
    public void deleteBook(Long id) {
        log.debug("Deleting book id: {}", id);
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
        log.info("Book deleted successfully with id: {}", id);
    }

    private BookDTO convertToDTO(Book book) {
        return new BookDTO(book.getId(), book.getTitle(), book.getAuthor(),
                book.getCategory(), book.getQuantity());
    }

    private Book convertToEntity(BookDTO dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setCategory(dto.getCategory());
        book.setQuantity(dto.getQuantity());
        return book;
    }
}