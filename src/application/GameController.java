package application;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;

import java.io.InputStream;
import java.util.*;

public class GameController {

    @FXML private Label titleLabel;
    @FXML private Label wordLabel;
    @FXML private Label selectedWordLabel;
    @FXML private FlowPane letterPane;
    @FXML private Button restartBtn;
    @FXML private ImageView wordImage;

    // Map of words to image file paths (adjust path if using subfolder)
    private Map<String, String> wordImages = new LinkedHashMap<>();
    private List<String> words;
    private String currentWord;
    private StringBuilder userInput = new StringBuilder();
    private int wordIndex = 0;

    @FXML
    public void initialize() {
        // Map words to filenames; use leading slash if images are in a subfolder of classpath
        // Example if images in resources/images/: "/images/apple.png"
        wordImages.put("APPLE", "apple.png");
        wordImages.put("CLOUD", "cloud.png");
        wordImages.put("HOUSE", "house.png");
        wordImages.put("JAVA", "java.png");
        wordImages.put("WORLD", "world.png");

        // Shuffle words
        words = new ArrayList<>(wordImages.keySet());
        Collections.shuffle(words);

        // Load first word
        loadNewWord();
    }

    private void loadNewWord() {
        if (wordIndex >= words.size()) {
            showMessage("🎉 Congratulations! You solved all words.");
            return;
        }

        currentWord = words.get(wordIndex);
        wordLabel.setText("Unscramble (" + currentWord.length() + " letters):");
        userInput.setLength(0);
        selectedWordLabel.setText("");
        letterPane.getChildren().clear();
        restartBtn.setVisible(false);

        // Load the corresponding image
        String imgPath = wordImages.get(currentWord);
        InputStream is = getClass().getResourceAsStream(imgPath);
        if (is != null) {
            wordImage.setImage(new Image(is));
        } else {
            System.out.println("Image not found: " + imgPath);
            wordImage.setImage(null);
        }

        // Shuffle letters for buttons
        List<Character> chars = new ArrayList<>();
        for (char c : currentWord.toCharArray()) chars.add(c);
        Collections.shuffle(chars);

        // Create buttons for each letter
        for (char c : chars) {
            Button btn = new Button(String.valueOf(c));
            btn.setStyle("-fx-font-size:16; -fx-padding:10;");
            btn.setOnAction(e -> {
                userInput.append(c);
                selectedWordLabel.setText(userInput.toString());
                btn.setDisable(true);

                if (userInput.length() == currentWord.length()) {
                    checkAnswer();
                }
            });
            letterPane.getChildren().add(btn);
        }
    }

    private void checkAnswer() {
        if (userInput.toString().equals(currentWord)) {
            wordIndex++;
            loadNewWord();
        } else {
            showMessage("❌ Wrong Answer! Try Again.");
        }
    }

    private void showMessage(String message) {
        titleLabel.setText(message);
        wordLabel.setText("");
        selectedWordLabel.setText("");
        letterPane.getChildren().clear();
        wordImage.setImage(null);
        restartBtn.setVisible(true);
    }

    @FXML
    private void restartGame() {
        wordIndex = 0;
        restartBtn.setVisible(false);
        titleLabel.setText("Jumbled Word Game");
        Collections.shuffle(words);
        loadNewWord();
    }
}
