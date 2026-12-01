package com.cscfinal;

public class PhysicalBook extends BookAbstract implements Searchable {
    private String coverType;

    public PhysicalBook(String title, String author, int wordCount, String genre, String summary, boolean owned, int rating, String coverType) {
        this(title, author, wordCount, 0, genre, summary, owned, rating, coverType);
    }

    public PhysicalBook(String title, String author, int wordCount, int pageCount, String genre, String summary, boolean owned, int rating, String coverType) {
        super(title, author, wordCount, pageCount, genre, summary, owned, rating);
        this.coverType = coverType;
    }

    public String getCoverType() {
        return coverType;
    }

    public void setCoverType(String coverType) {
        this.coverType = coverType;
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
        // Physical books do not have a reader, so this method will always return false
        return false;
    }

}
