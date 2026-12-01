package com.cscfinal;

public class Ebook extends BookAbstract implements Searchable {
    private String platform;
    private boolean available;

    public Ebook(String title, String author, int wordCount, String genre, String summary, boolean owned, int rating, String platform, boolean available) {
        this(title, author, wordCount, 0, genre, summary, owned, rating, platform, available);
    }

    public Ebook(String title, String author, int wordCount, int pageCount, String genre, String summary, boolean owned, int rating, String platform, boolean available) {
        super(title, author, wordCount, pageCount, genre, summary, owned, rating);
        this.platform = platform;
        this.available = available;
    }

    public String getPlatform() {
        return platform;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public void setAvailable(boolean available) {
        this.available = available;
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

    public boolean searchByreader(String reader) {
        // Ebooks do not have a reader, so this method will always return false
        return false;
    }



}
