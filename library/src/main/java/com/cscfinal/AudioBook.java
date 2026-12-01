package com.cscfinal;

public class AudioBook extends BookAbstract implements Searchable {
    
     private double duration;
     private String platform;
     private String readBy;


    public AudioBook(String title, String author, int wordCount, String genre, String summary, boolean owned, int rating, String readBy, double duration) {
        this(title, author, wordCount, 0, genre, summary, owned, rating, readBy, duration);
    }

    public AudioBook(String title, String author, int wordCount, int pageCount, String genre, String summary, boolean owned, int rating, String readBy, double duration) {
        super(title, author, wordCount, pageCount, genre, summary, owned, rating);
        this.readBy = readBy;
        this.duration = duration;
    }

    public String getReadBy() {
        return readBy;
    }

    public double getDuration() {
        return duration;
    }

    public void setReadBy(String readBy) {
        this.readBy = readBy;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    @Override 
    public boolean searchByTitle(String title) {
        return getTitle().equalsIgnoreCase(title);
    }

    @Override 
    public boolean searchByAuthor(String author) {
        return getAuthor().equalsIgnoreCase(author);
    }

    @Override
    public boolean searchByGenre(String genre) {
        return getGenre().equalsIgnoreCase(genre);
    }

    @Override
    public boolean searchByRating(int rating) {
        return getRating() == rating;
    }

    @Override
    public boolean searchByWordCount(int wordCount) {
        return getWordCount() == wordCount;
    }

    
    public boolean searchByreader(String readBy) {
        return getReadBy().equalsIgnoreCase(readBy);
    }
    
}
