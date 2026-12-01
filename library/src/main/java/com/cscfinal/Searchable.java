package com.cscfinal;

public interface Searchable {
    // Method to search for a book by title
    boolean searchByTitle(String title);
    // Method to search for a book by author
    boolean searchByAuthor(String author);
    // Method to search for a book by genre
    boolean searchByGenre(String genre);
    // Method to search for a book by rating
    boolean searchByRating(int rating);
    // Method to search for a book by word count
    boolean searchByWordCount(int wordCount);
    // Method to search for a book by reader
    boolean searchByreader(String reader);
    
}
