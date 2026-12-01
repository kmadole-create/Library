# Library
Final Project for CSC325
A JavaFX desktop application for managing a personal shelf of physical books, e-books, and audiobooks. It supports searching, filtering, sorting, ratings, favorites, reading-time estimates, and saving/loading library files.

## Requirements

- JDK 25 (the project compiles with Java release 25)
- Apache Maven 3.x
- A desktop environment capable of running JavaFX

Make sure `java` and `mvn` are available on your `PATH`. On Windows, configure `JAVA_HOME` to point to your JDK installation if needed.

## Compile and run

Open PowerShell or a terminal in the project root (the directory containing `pom.xml`), then run:

```powershell
mvn clean compile
```

To launch the application:

```powershell
mvn clean javafx:run
```

Maven resolves the JavaFX and Maven plugin dependencies on the first run. The JavaFX Maven plugin launches `com.cscfinal.App`; no separate JavaFX SDK installation is normally needed.

## Dependencies

The application uses:

- JavaFX Controls 27.0.1 for the desktop UI
- JavaFX FXML 27.0.1 for loading the interface
- Apache Maven for compilation, dependency resolution, and launching

The JavaFX libraries are declared in `pom.xml` and are downloaded by Maven.

## Setup and saved data

No separate account, database, or configuration file is required. On first launch, the app starts with an empty shelf. It automatically saves changes to:

- Windows: `%USERPROFILE%\.library\library.properties`
- macOS/Linux: `~/.library/library.properties`

Use **Save As…** to save to another  file, or **Load** to replace the current shelf with a saved library file. Loading asks for confirmation before replacing the shelf. The default saved library is loaded automatically the next time the app starts.

## Basic usage

1. Select **+ Add a book** and enter its title, author, genre, word count, page count, and summary. Choose the media type and enter any type-specific details (cover type, e-book platform, or audiobook narrator and duration). Word and page counts must be non-negative; audiobook duration must be greater than zero.
2. Select a book on the shelf to view its details. Set a rating from 1 to 5, mark it as a favorite, or remove it from the shelf.
3. Use the search field to find books by title, author, genre, summary, word count, or page count. Use the genre menu and sort menu to narrow or reorder the shelf.
4. Set **Reading speed** in words per minute (1–2000) to update the selected book's estimated reading time.
5. Select **Rating insights** to see average ratings grouped by genre and author.

Changes to books, ratings, favorites, and reading speed are saved automatically. Use **Save** to explicitly save the current library and **Save As…** to choose a different save file.
