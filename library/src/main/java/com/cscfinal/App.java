package com.cscfinal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

/**
 * JavaFX App
 */
public class App extends Application {

    private static Scene scene;
    private static Library library;
    private static UserData userData;
    private static Path dataFile = LibraryStore.defaultFile();

    public void start(Stage stage) throws IOException {
        try {
            LibraryStore.Data data = LibraryStore.load();
            library = data.library();
            userData = data.userData();
        } catch (IOException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Could not load library");
            alert.setHeaderText("Your saved library could not be opened.");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            throw exception;
        }

        scene = new Scene(loadFXML("primary"), 1120, 760);
        scene.getStylesheets().add(App.class.getResource("app.css").toExternalForm());
        stage.setTitle("Your Library");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    static Library getLibrary() {
        return library;
    }

    static UserData getUserData() {
        return userData;
    }

    static Path getDataFile() {
        return dataFile;
    }

    static void saveData() throws IOException {
        LibraryStore.save(library, userData, dataFile);
    }

    static void saveDataAs(Path file) throws IOException {
        LibraryStore.save(library, userData, file);
        dataFile = file;
    }

    static void loadData(Path file) throws IOException {
        LibraryStore.Data loadedData = LibraryStore.load(file);
        applyLoadedData(loadedData, file);
    }

    static void applyLoadedData(LibraryStore.Data loadedData, Path file) {
        library.getBooks().clear();
        library.getBooks().addAll(loadedData.library().getBooks());
        userData.setWpm(loadedData.userData().getWpm());
        dataFile = file;
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }

}