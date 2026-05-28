package com.example.ss13baitapdaugio.repository;

import com.example.ss13baitapdaugio.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
}