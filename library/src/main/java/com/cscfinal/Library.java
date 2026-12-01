package com.cscfinal;

import java.util.List;
import java.util.stream.Collectors;

public class Library {
    // Library class to manage a collection of books
    private final List<BookAbstract> books;
    
    public Library(List<BookAbstract> books) {
        this.books = books;
    }

    public List<BookAbstract> getBooks() {
        return books;
    }

    public void addBook(BookAbstract book) {
        books.add(book);
    }

    public void removeBook(BookAbstract book) {
        books.remove(book);
    }

    public List<BookAbstract> searchByTitle(String title) {
        return books.stream()
                .filter(book -> book.searchByTitle(title))
                .collect(Collectors.toList());
    }

    public List<BookAbstract> searchByAuthor(String author) {
        return books.stream()
                .filter(book -> book.searchByAuthor(author))
                .collect(Collectors.toList());
    }

    public List<BookAbstract> searchByGenre(String genre) {
        return books.stream()
                .filter(book -> book.searchByGenre(genre))
                .collect(Collectors.toList());
    }

    public List<BookAbstract> searchByRating(int rating) {
        return books.stream()
                .filter(book -> book.searchByRating(rating))
                .collect(Collectors.toList());
    }

    public List<BookAbstract> searchByWordCount(int wordCount) {
        return books.stream()
                .filter(book -> book.searchByWordCount(wordCount))
                .collect(Collectors.toList());
    }

    public List<BookAbstract> searchByreader(String reader) {
        return books.stream()
                .filter(book -> book.searchByreader(reader))
                .collect(Collectors.toList());
    }

    
}
