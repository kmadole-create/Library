package com.cscfinal;

public abstract class BookAbstract implements Searchable {
	private  String title;
	private  String author;
	private  int wordCount;
    private int pageCount;
    private String genre;
    private String summary;
    private boolean owned;
    private int rating;
    private boolean favorite;
    

	protected BookAbstract(String title, String author, int wordCount, String genre, String summary, boolean owned, int rating) {
        this(title, author, wordCount, 0, genre, summary, owned, rating);
    }

    protected BookAbstract(String title, String author, int wordCount, int pageCount, String genre, String summary, boolean owned, int rating) {
		this.title = title;
		this.author = author;
		this.wordCount = wordCount;
        this.pageCount = pageCount;
		this.genre = genre;
		this.summary = summary;
		this.owned = owned;
		this.rating = rating;
		this.favorite = false;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public int getWordCount() {
		return wordCount;
	}

    public int getPageCount() {
        return pageCount;
    }
    
    public String getGenre() {
        return genre;
    }

    public String getSummary() {
        return summary;
    }

    public boolean isOwned() {
        return owned;
    }

    public int getRating() {
        return rating;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setTitle(String title) {
        this.title = title;
    }
     
    public void setAuthor(String author) {
        this.author = author;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }

    public void setPageCount(int pageCount) {
        this.pageCount = pageCount;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public void setOwned(boolean owned) {
        this.owned = owned;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

  

}
