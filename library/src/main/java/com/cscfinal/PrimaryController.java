package com.cscfinal;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

public class PrimaryController {
    private static final String ALL_GENRES = "All genres";
    private final ExecutorService fileExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "library-file-worker");
        thread.setDaemon(true);
        return thread;
    });

    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;
    @FXML private ComboBox<String> sortOrder;
    @FXML private FlowPane bookGrid;
    @FXML private Label bookCount;
    @FXML private Label statsLabel;
    @FXML private VBox detailsPane;
    @FXML private Label detailTitle;
    @FXML private Label detailAuthor;
    @FXML private Label detailType;
    @FXML private Label detailFacts;
    @FXML private Label detailSummary;
    @FXML private Label readingTime;
    @FXML private ComboBox<Integer> ratingCombo;
    @FXML private CheckBox favoriteCheck;
    @FXML private Button removeButton;
    @FXML private TextField wpmField;

    private final Library library = App.getLibrary();
    private final UserData userData = App.getUserData();
    private BookAbstract selectedBook;

    @FXML
    private void initialize() {
        genreFilter.setItems(FXCollections.observableArrayList(ALL_GENRES));
        genreFilter.setValue(ALL_GENRES);
        sortOrder.setItems(FXCollections.observableArrayList("Recently added", "Title A–Z", "Author A–Z", "Genre"));
        sortOrder.setValue("Recently added");
        ratingCombo.setItems(FXCollections.observableArrayList(0, 1, 2, 3, 4, 5));
        ratingCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer rating) {
                if (rating == null || rating == 0) {
                    return "Not rated";
                }
                return "★".repeat(rating) + "☆".repeat(5 - rating);
            }

            @Override
            public Integer fromString(String value) {
                return 0;
            }
        });
        ratingCombo.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Integer rating, boolean empty) {
                super.updateItem(rating, empty);
                setText(empty || rating == null ? null : ratingCombo.getConverter().toString(rating));
            }
        });
        wpmField.setText(Integer.toString(userData.getWpm()));

        searchField.textProperty().addListener((observable, oldValue, newValue) -> refreshShelf());
        genreFilter.valueProperty().addListener((observable, oldValue, newValue) -> refreshShelf());
        sortOrder.valueProperty().addListener((observable, oldValue, newValue) -> refreshShelf());
        wpmField.setOnAction(event -> updateReadingSpeed());
        wpmField.focusedProperty().addListener((observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                updateReadingSpeed();
            }
        });
        ratingCombo.setOnAction(event -> updateRating());
        favoriteCheck.setOnAction(event -> updateFavorite());

        refreshShelf();
        showDetails(null);
    }

    @FXML
    private void addBook() {
        Dialog<BookAbstract> dialog = new Dialog<>();
        dialog.setTitle("Add a book");
        dialog.setHeaderText("Add a new book to your shelf");

        ButtonType addButtonType = new ButtonType("Add to shelf", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        TextField title = new TextField();
        TextField author = new TextField();
        TextField genre = new TextField();
        TextArea summary = new TextArea();
        summary.setPrefRowCount(3);
        TextField words = new TextField();
        TextField pages = new TextField();
        ComboBox<String> mediaType = new ComboBox<>(FXCollections.observableArrayList(
                "Physical book", "E-book", "Audiobook"));
        mediaType.setValue("Physical book");
        ComboBox<Integer> rating = new ComboBox<>(FXCollections.observableArrayList(0, 1, 2, 3, 4, 5));
        rating.setValue(0);
        TextField formatOrNarrator = new TextField("Paperback");
        TextField duration = new TextField();
        CheckBox owned = new CheckBox("I own this book");
        owned.setSelected(true);

        Label formatLabel = new Label("Cover type");
        Label durationLabel = new Label("Duration (hours)");
        mediaType.valueProperty().addListener((observable, oldValue, newValue) -> {
            if ("E-book".equals(newValue)) {
                formatLabel.setText("Platform");
                formatOrNarrator.setPromptText("e.g. Kindle");
                formatOrNarrator.clear();
            } else if ("Audiobook".equals(newValue)) {
                formatLabel.setText("Narrator");
                formatOrNarrator.setPromptText("Narrator name");
                formatOrNarrator.clear();
            } else {
                formatLabel.setText("Cover type");
                formatOrNarrator.setPromptText("Paperback or hardcover");
                formatOrNarrator.setText("Paperback");
            }
            durationLabel.setVisible("Audiobook".equals(newValue));
            durationLabel.setManaged("Audiobook".equals(newValue));
            duration.setVisible("Audiobook".equals(newValue));
            duration.setManaged("Audiobook".equals(newValue));
        });
        durationLabel.setVisible(false);
        durationLabel.setManaged(false);
        duration.setVisible(false);
        duration.setManaged(false);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(12));
        addFormRow(form, 0, "Title", title);
        addFormRow(form, 1, "Author", author);
        addFormRow(form, 2, "Genre", genre);
        addFormRow(form, 3, "Summary", summary);
        addFormRow(form, 4, "Word count", words);
        addFormRow(form, 5, "Page count", pages);
        addFormRow(form, 6, "Format", mediaType);
        addFormRow(form, 7, "Rating", rating);
        form.add(formatLabel, 0, 8);
        form.add(formatOrNarrator, 1, 8);
        form.add(durationLabel, 0, 9);
        form.add(duration, 1, 9);
        form.add(owned, 1, 10);
        dialog.getDialogPane().setContent(form);

        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> title.getText().isBlank()
                        || author.getText().isBlank()
                        || genre.getText().isBlank()
                        || !isNonNegativeInteger(words.getText())
                        || !isNonNegativeInteger(pages.getText())
                        || ("Audiobook".equals(mediaType.getValue()) && !isPositiveDecimal(duration.getText())),
                title.textProperty(), author.textProperty(), genre.textProperty(),
                words.textProperty(), pages.textProperty(), duration.textProperty(), mediaType.valueProperty()));

        dialog.setResultConverter(button -> {
            if (button != addButtonType) {
                return null;
            }
            int wordCount = Integer.parseInt(words.getText().trim());
            int pageCount = Integer.parseInt(pages.getText().trim());
            int bookRating = rating.getValue();
            String bookTitle = title.getText().trim();
            String bookAuthor = author.getText().trim();
            String bookGenre = genre.getText().trim();
            String bookSummary = summary.getText().trim();
            String format = formatOrNarrator.getText().trim();

            return switch (mediaType.getValue()) {
                case "E-book" -> new Ebook(bookTitle, bookAuthor, wordCount, pageCount, bookGenre,
                        bookSummary, owned.isSelected(), bookRating, format, true);
                case "Audiobook" -> new AudioBook(bookTitle, bookAuthor, wordCount, pageCount, bookGenre,
                        bookSummary, owned.isSelected(), bookRating, format, Double.parseDouble(duration.getText().trim()));
                default -> new PhysicalBook(bookTitle, bookAuthor, wordCount, pageCount, bookGenre,
                        bookSummary, owned.isSelected(), bookRating, format);
            };
        });

        Optional<BookAbstract> result = dialog.showAndWait();
        result.ifPresent(book -> {
            library.addBook(book);
            selectedBook = book;
            refreshShelf();
            showDetails(book);
            saveData();
        });
    }

    @FXML
    private void removeBook() {
        if (selectedBook == null) {
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove book");
        confirmation.setHeaderText("Remove “" + selectedBook.getTitle() + "” from your shelf?");
        confirmation.setContentText("This book will be removed from your saved library.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            library.removeBook(selectedBook);
            selectedBook = null;
            refreshShelf();
            showDetails(null);
            saveData();
        }
    }

    @FXML
    private void saveLibrary() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws IOException {
                App.saveData();
                return null;
            }
        };
        task.setOnSucceeded(event ->
                showInformation("Library saved", "Saved to:\n" + App.getDataFile()));
        task.setOnFailed(event -> showError(
                "Your library could not be saved: " + taskExceptionMessage(task)));
        fileExecutor.execute(task);
    }

    @FXML
    private void saveLibraryAs() {
        FileChooser chooser = createLibraryFileChooser("Save library");
        chooser.setInitialFileName("reading-room-library.properties");
        java.io.File selectedFile = chooser.showSaveDialog(searchField.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        Path file = ensurePropertiesExtension(selectedFile.toPath());
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws IOException {
                App.saveDataAs(file);
                return null;
            }
        };
        task.setOnSucceeded(event ->
                showInformation("Library saved", "Saved to:\n" + file.toAbsolutePath()));
        task.setOnFailed(event -> showError(
                "Your library could not be saved: " + taskExceptionMessage(task)));
        fileExecutor.execute(task);
    }

    @FXML
    private void loadLibrary() {
        FileChooser chooser = createLibraryFileChooser("Load library");
        java.io.File selectedFile = chooser.showOpenDialog(searchField.getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Load library");
        confirmation.setHeaderText("Replace the current shelf with the selected library?");
        confirmation.setContentText("Your current library will remain saved in its existing file.");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        Path file = selectedFile.toPath();
        Task<LibraryStore.Data> task = new Task<>() {
            @Override
            protected LibraryStore.Data call() throws IOException {
                return LibraryStore.load(file);
            }
        };
        task.setOnSucceeded(event -> {
            App.applyLoadedData(task.getValue(), file);
            selectedBook = null;
            wpmField.setText(Integer.toString(userData.getWpm()));
            refreshShelf();
            showDetails(null);
            showInformation("Library loaded", "Loaded " + library.getBooks().size()
                    + " books from:\n" + file.toAbsolutePath());
        });
        task.setOnFailed(event -> showError(
                "The selected library could not be loaded: " + taskExceptionMessage(task)));
        fileExecutor.execute(task);
    }

    private FileChooser createLibraryFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Reading Room library (*.properties)", "*.properties"));
        Path currentDirectory = App.getDataFile().toAbsolutePath().getParent();
        if (currentDirectory != null && java.nio.file.Files.isDirectory(currentDirectory)) {
            chooser.setInitialDirectory(currentDirectory.toFile());
        }
        return chooser;
    }

    private static Path ensurePropertiesExtension(Path file) {
        return file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".properties")
                ? file
                : file.resolveSibling(file.getFileName() + ".properties");
    }

    @FXML
    private void updateFavorite() {
        if (selectedBook == null) {
            return;
        }
        selectedBook.setFavorite(favoriteCheck.isSelected());
        updateStats();
        saveData();
    }

    @FXML
    private void showRatingInsights() {
        String insights = buildRatingInsights("By genre", BookAbstract::getGenre)
                + "\n\n"
                + buildRatingInsights("By author", BookAbstract::getAuthor);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Rating insights");
        alert.setHeaderText("Your ratings by genre and author");
        alert.setContentText(insights.isBlank()
                ? "Rate a book to see your average ratings by genre and author."
                : insights);
        alert.getDialogPane().setMinWidth(380);
        alert.showAndWait();
    }

    private String buildRatingInsights(String heading, Function<BookAbstract, String> groupBy) {
        Map<String, Double> averages = library.getBooks().stream()
                .filter(book -> book.getRating() > 0)
                .collect(Collectors.groupingBy(
                        book -> groupBy.apply(book).isBlank() ? "Unspecified" : groupBy.apply(book),
                        Collectors.averagingInt(BookAbstract::getRating)));
        String rows = averages.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER))
                .map(entry -> String.format("%s: %.1f / 5", entry.getKey(), entry.getValue()))
                .collect(Collectors.joining("\n"));
        return heading + (rows.isEmpty() ? "\nNo ratings yet." : "\n" + rows);
    }

    private static void addFormRow(GridPane form, int row, String label, Node control) {
        form.add(new Label(label), 0, row);
        form.add(control, 1, row);
    }

    private void refreshShelf() {
        List<BookAbstract> books = new ArrayList<>(library.getBooks());
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String genre = genreFilter.getValue();
        books.removeIf(book -> (!query.isEmpty() && !matches(book, query))
                || (genre != null && !ALL_GENRES.equals(genre) && !genre.equalsIgnoreCase(book.getGenre())));

        switch (sortOrder.getValue() == null ? "" : sortOrder.getValue()) {
            case "Title A–Z" -> books.sort(Comparator.comparing(BookAbstract::getTitle, String.CASE_INSENSITIVE_ORDER));
            case "Author A–Z" -> books.sort(Comparator.comparing(BookAbstract::getAuthor, String.CASE_INSENSITIVE_ORDER));
            case "Genre" -> books.sort(Comparator.comparing(BookAbstract::getGenre, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(BookAbstract::getTitle, String.CASE_INSENSITIVE_ORDER));
            default -> { }
        }

        bookGrid.getChildren().clear();
        for (BookAbstract book : books) {
            bookGrid.getChildren().add(createBookCard(book));
        }
        bookCount.setText(books.size() + (books.size() == 1 ? " book" : " books"));
        updateGenres();
        updateStats();
        if (selectedBook != null && !library.getBooks().contains(selectedBook)) {
            showDetails(null);
        }
    }

    private Button createBookCard(BookAbstract book) {
        Label title = new Label(book.getTitle());
        title.getStyleClass().add("book-card-title");
        title.setWrapText(true);
        title.setMaxWidth(112);

        Label author = new Label(book.getAuthor());
        author.getStyleClass().add("book-card-author");
        author.setWrapText(true);
        author.setMaxWidth(112);

        Label type = new Label(mediaTypeOf(book));
        type.getStyleClass().add("book-card-type");

        VBox content = new VBox(10, title, author, type);
        content.getStyleClass().add("book-card-content");

        Button card = new Button();
        card.setGraphic(content);
        card.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        card.setAccessibleText(book.getTitle() + " by " + book.getAuthor());
        card.getStyleClass().addAll("book-card", "spine-" + Math.floorMod(book.getGenre().hashCode(), 5));
        if (book == selectedBook) {
            card.getStyleClass().add("book-card-selected");
        }
        card.setOnAction(event -> {
            selectedBook = book;
            refreshShelf();
            showDetails(book);
        });
        return card;
    }

    private boolean matches(BookAbstract book, String query) {
        return contains(book.getTitle(), query)
                || contains(book.getAuthor(), query)
                || contains(book.getGenre(), query)
                || contains(book.getSummary(), query)
                || Integer.toString(book.getWordCount()).contains(query)
                || Integer.toString(book.getPageCount()).contains(query);
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private void updateGenres() {
        String selectedGenre = genreFilter.getValue();
        List<String> genres = library.getBooks().stream()
                .map(BookAbstract::getGenre)
                .filter(genre -> genre != null && !genre.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
        genreFilter.getItems().setAll(ALL_GENRES);
        genreFilter.getItems().addAll(genres);
        genreFilter.setValue(genres.contains(selectedGenre) ? selectedGenre : ALL_GENRES);
    }

    private void updateStats() {
        long favorites = library.getBooks().stream().filter(BookAbstract::isFavorite).count();
        statsLabel.setText(library.getBooks().size() + " on your shelf  ·  " + favorites + " favorites");
    }

    private void showDetails(BookAbstract book) {
        selectedBook = book;
        boolean hasSelection = book != null;
        detailsPane.setVisible(true);
        detailsPane.setManaged(true);
        ratingCombo.setDisable(!hasSelection);
        favoriteCheck.setDisable(!hasSelection);
        removeButton.setDisable(!hasSelection);
        if (!hasSelection) {
            detailTitle.setText("Choose a book");
            detailAuthor.setText("Select a spine to see its details.");
            detailType.setText("YOUR READING SHELF");
            detailFacts.setText("Genre, length, rating, and ownership details will appear here.");
            detailSummary.setText("Add a book to start building your personal library.");
            readingTime.setText("Your estimated reading time will appear here.");
            ratingCombo.setValue(0);
            favoriteCheck.setSelected(false);
            return;
        }

        detailTitle.setText(book.getTitle());
        detailAuthor.setText("by " + book.getAuthor());
        detailType.setText(mediaTypeOf(book) + (book.isOwned() ? "  ·  Owned" : "  ·  To read"));
        detailFacts.setText(book.getGenre() + "  ·  " + book.getPageCount() + " pages  ·  "
                + String.format("%,d", book.getWordCount()) + " words");
        detailSummary.setText(book.getSummary().isBlank() ? "No summary added." : book.getSummary());
        ratingCombo.setValue(book.getRating());
        favoriteCheck.setSelected(book.isFavorite());
        updateReadingTime();
    }

    private void updateRating() {
        if (selectedBook == null || ratingCombo.getValue() == null) {
            return;
        }
        selectedBook.setRating(ratingCombo.getValue());
        updateStats();
        refreshShelf();
        saveData();
    }

    private void updateReadingSpeed() {
        try {
            int wpm = Integer.parseInt(wpmField.getText().trim());
            if (wpm < 1 || wpm > 2000) {
                throw new NumberFormatException("Reading speed must be from 1 to 2000 WPM.");
            }
            userData.setWpm(wpm);
            wpmField.setStyle("");
            updateReadingTime();
            saveData();
        } catch (NumberFormatException exception) {
            wpmField.setStyle("-fx-border-color: #b94b3f;");
            showError("Enter a reading speed between 1 and 2000 words per minute.");
        }
    }

    private void updateReadingTime() {
        if (selectedBook == null) {
            readingTime.setText("Select a book to see its estimated reading time.");
            return;
        }
        int wpm = Math.max(1, userData.getWpm());
        int minutes = (int) Math.ceil((double) selectedBook.getWordCount() / wpm);
        if (minutes < 60) {
            readingTime.setText("About " + minutes + " minutes at " + wpm + " WPM");
        } else {
            int hours = minutes / 60;
            int remainingMinutes = minutes % 60;
            readingTime.setText("About " + hours + " hr " + remainingMinutes + " min at " + wpm + " WPM");
        }
    }

    private static String mediaTypeOf(BookAbstract book) {
        if (book instanceof AudioBook) {
            return "Audiobook";
        }
        if (book instanceof Ebook) {
            return "E-book";
        }
        return "Physical book";
    }

    private void saveData() {
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws IOException {
                App.saveData();
                return null;
            }
        };
        task.setOnFailed(event -> showError(
                "Your changes could not be saved: " + taskExceptionMessage(task)));
        fileExecutor.execute(task);
    }

    private static String taskExceptionMessage(Task<?> task) {
        Throwable exception = task.getException();
        return exception == null ? "An unknown error occurred." : exception.getMessage();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Library error");
        alert.setHeaderText("Something went wrong");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("The Reading Room");
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static boolean isNonNegativeInteger(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            return Integer.parseInt(value.trim()) >= 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static boolean isPositiveDecimal(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            return Double.parseDouble(value.trim()) > 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }
}
