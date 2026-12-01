package com.cscfinal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class LibraryStore {
    private static final Path DEFAULT_FILE = Path.of(System.getProperty("user.home"), ".library", "library.properties");

    private LibraryStore() {
    }

    public static Data load() throws IOException {
        if (Files.notExists(DEFAULT_FILE)) {
            return new Data(new Library(new ArrayList<>()), new UserData(200));
        }
        return load(DEFAULT_FILE);
    }

    public static Data load(Path file) throws IOException {

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }

        try {
            int count = integerProperty(properties, "book.count", 0);
            int wpm = integerProperty(properties, "user.wpm", 200);
            List<BookAbstract> books = new ArrayList<>();
            for (int index = 0; index < count; index++) {
                books.add(readBook(properties, "book." + index + "."));
            }
            return new Data(new Library(books), new UserData(wpm));
        } catch (IllegalArgumentException exception) {
            throw new IOException("Saved library data contains an invalid value.", exception);
        }
    }

    public static void save(Library library, UserData userData) throws IOException {
        save(library, userData, DEFAULT_FILE);
    }

    public static void save(Library library, UserData userData, Path file) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("book.count", Integer.toString(library.getBooks().size()));
        properties.setProperty("user.wpm", Integer.toString(userData.getWpm()));

        for (int index = 0; index < library.getBooks().size(); index++) {
            writeBook(properties, "book." + index + ".", library.getBooks().get(index));
        }

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream output = Files.newOutputStream(file)) {
            properties.store(output, "The library");
        }
    }

    public static Path defaultFile() {
        return DEFAULT_FILE;
    }

    private static BookAbstract readBook(Properties properties, String prefix) {
        String title = properties.getProperty(prefix + "title", "");
        String author = properties.getProperty(prefix + "author", "");
        int wordCount = integerProperty(properties, prefix + "wordCount", 0);
        int pageCount = integerProperty(properties, prefix + "pageCount", 0);
        String genre = properties.getProperty(prefix + "genre", "");
        String summary = properties.getProperty(prefix + "summary", "");
        boolean owned = Boolean.parseBoolean(properties.getProperty(prefix + "owned", "false"));
        int rating = integerProperty(properties, prefix + "rating", 0);
        String type = properties.getProperty(prefix + "type", "Physical book");

        BookAbstract book = switch (type) {
            case "E-book" -> new Ebook(title, author, wordCount, pageCount, genre, summary, owned, rating,
                    properties.getProperty(prefix + "platform", ""), Boolean.parseBoolean(properties.getProperty(prefix + "available", "true")));
            case "Audiobook" -> new AudioBook(title, author, wordCount, pageCount, genre, summary, owned, rating,
                    properties.getProperty(prefix + "narrator", ""),
                    Double.parseDouble(properties.getProperty(prefix + "duration", "0")));
            case "Physical book" -> new PhysicalBook(title, author, wordCount, pageCount, genre, summary, owned, rating,
                    properties.getProperty(prefix + "coverType", "Paperback"));
            default -> throw new IllegalArgumentException("Unknown book type: " + type);
        };
        book.setFavorite(Boolean.parseBoolean(properties.getProperty(prefix + "favorite", "false")));
        return book;
    }

    private static void writeBook(Properties properties, String prefix, BookAbstract book) {
        properties.setProperty(prefix + "title", book.getTitle());
        properties.setProperty(prefix + "author", book.getAuthor());
        properties.setProperty(prefix + "wordCount", Integer.toString(book.getWordCount()));
        properties.setProperty(prefix + "pageCount", Integer.toString(book.getPageCount()));
        properties.setProperty(prefix + "genre", book.getGenre());
        properties.setProperty(prefix + "summary", book.getSummary());
        properties.setProperty(prefix + "owned", Boolean.toString(book.isOwned()));
        properties.setProperty(prefix + "rating", Integer.toString(book.getRating()));
        properties.setProperty(prefix + "favorite", Boolean.toString(book.isFavorite()));

        if (book instanceof AudioBook audioBook) {
            properties.setProperty(prefix + "type", "Audiobook");
            properties.setProperty(prefix + "narrator", audioBook.getReadBy());
            properties.setProperty(prefix + "duration", Double.toString(audioBook.getDuration()));
        } else if (book instanceof Ebook ebook) {
            properties.setProperty(prefix + "type", "E-book");
            properties.setProperty(prefix + "platform", ebook.getPlatform());
            properties.setProperty(prefix + "available", Boolean.toString(ebook.isAvailable()));
        } else if (book instanceof PhysicalBook physicalBook) {
            properties.setProperty(prefix + "type", "Physical book");
            properties.setProperty(prefix + "coverType", physicalBook.getCoverType());
        }
    }

    private static int integerProperty(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    public record Data(Library library, UserData userData) {
    }
}
