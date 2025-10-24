import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.lang.reflect.Type;


public class FlashcardApp {

    // --- UI Components ---
    private JFrame frame;
    private JLabel numberLabel, questionLabel, answerLabel;
    private JButton revealButton;
    private JFileChooser fileChooser;

    // --- Data ---
    private ManualLinkedList cardList;
    private int currentCardIndex;

    // --- Styling ---
    private final Color bgColor = new Color(240, 243, 245);
    private final Color panelColor = Color.WHITE;
    private final Color textColor = new Color(45, 52, 54);
    private final Color primaryColor = new Color(0, 123, 255);
    private final Color hoverColor = new Color(0, 86, 179);
    private final Font questionFont = new Font("Segoe UI", Font.BOLD, 28);
    private final Font answerFont = new Font("Segoe UI", Font.PLAIN, 22);
    private final Font numberFont = new Font("Segoe UI", Font.ITALIC, 14);
    private final Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);


    /*
      Linked List to hold flashcards.
     */
    private class ManualLinkedList {

        private class Node {
            Flashcard data;
            Node next;

            Node(Flashcard data) {
                this.data = data;
                this.next = null;
            }
        }

        private Node head;
        private Node tail;
        private int size;

        public ManualLinkedList() {
            this.head = null;
            this.tail = null;
            this.size = 0;
        }

        /**
         * Adds a new flashcard to the end of the list.
         */
        public void add(Flashcard data) {
            Node newNode = new Node(data);
            if (isEmpty()) {
                head = newNode;
            } else {
                tail.next = newNode;
            }
            tail = newNode;
            size++;
        }

        /**
         * Gets the flashcard at a specific index. O(n) operation.
         */
        public Flashcard get(int index) {
            if (index < 0 || index >= size) {
                throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
            }
            Node current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current.data;
        }

        public int size() {
            return this.size;
        }

        public boolean isEmpty() {
            return this.size == 0;
        }

        public void clear() {
            this.head = null;
            this.tail = null;
            this.size = 0;
        }

        /**
         * Converts this manual list into a simple array for Gson serialization.
         */
        public Flashcard[] toArray() {
            Flashcard[] array = new Flashcard[this.size];
            Node current = head;
            int index = 0;
            while (current != null) {
                array[index++] = current.data;
                current = current.next;
            }
            return array;
        }
    }

    // ## END: Manual Linked List Implementation


    /**
     * Main application constructor.
     */
    public FlashcardApp() {
        cardList = new ManualLinkedList();
        currentCardIndex = 0;

        frame = new JFrame("Flash Cards");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 500);
        frame.setMinimumSize(new Dimension(500, 400));
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(bgColor);

        createMenuBar();
        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON Files", "json"));

        JPanel marginPanel = new JPanel(new BorderLayout());
        marginPanel.setBackground(bgColor);
        marginPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel cardPanel = createCardPanel();
        marginPanel.add(cardPanel, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel();

        frame.add(marginPanel, BorderLayout.CENTER);
        frame.add(buttonPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }

    /**
     * Creates the central white panel for Q&A.
     */
    private JPanel createCardPanel() {
        JPanel cardPanel = new JPanel(new BorderLayout(10, 10));
        cardPanel.setBackground(panelColor);

        Border lineBorder = BorderFactory.createLineBorder(new Color(223, 230, 233), 1);
        Border padding = new EmptyBorder(20, 20, 20, 20);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(lineBorder, padding));

        numberLabel = new JLabel(" ");
        numberLabel.setFont(numberFont);
        numberLabel.setForeground(Color.GRAY);
        cardPanel.add(numberLabel, BorderLayout.NORTH);

        JPanel qaPanel = new JPanel();
        qaPanel.setLayout(new BoxLayout(qaPanel, BoxLayout.Y_AXIS));
        qaPanel.setBackground(panelColor);

        questionLabel = new JLabel("Open a file or create a new deck to begin.", SwingConstants.CENTER);
        questionLabel.setFont(questionFont);
        questionLabel.setForeground(textColor);
        questionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        answerLabel = new JLabel("", SwingConstants.CENTER);
        answerLabel.setFont(answerFont);
        answerLabel.setForeground(textColor);
        answerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        answerLabel.setVisible(false);

        // Vertical 'glue' centers the Q&A text
        qaPanel.add(Box.createVerticalGlue());
        qaPanel.add(questionLabel);
        qaPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        qaPanel.add(answerLabel);
        qaPanel.add(Box.createVerticalGlue());

        cardPanel.add(qaPanel, BorderLayout.CENTER);
        return cardPanel;
    }

    /**
     * Creates the bottom panel for the main button.
     */
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(bgColor);
        buttonPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        revealButton = new JButton("Show Answer");
        revealButton.setPreferredSize(new Dimension(200, 50));
        styleRevealButton();
        revealButton.addActionListener(e -> handleButtonPress());

        buttonPanel.add(revealButton);
        return buttonPanel;
    }

    /**
     * Creates the top menu bar.
     */
    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu newDeckMenu = new JMenu("New Deck");
        JMenu openMenu = new JMenu("Open");
        JMenu saveMenu = new JMenu("Save As...");

        // Use MouseListeners to make JMenus act like buttons
        newDeckMenu.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { createNewDeck(); }
        });

        openMenu.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { openFile(); }
        });

        saveMenu.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { saveFile(); }
        });

        menuBar.add(newDeckMenu);
        menuBar.add(openMenu);
        menuBar.add(saveMenu);

        frame.setJMenuBar(menuBar);
    }

    /**
     * Shows a dialog to create a new deck, card by card.
     */
    private void createNewDeck() {
        cardList.clear();

        while (true) {
            // Create a panel with two text areas for Q&A
            JPanel cardCreationPanel = new JPanel(new BorderLayout(5, 5));
            cardCreationPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

            JTextArea questionArea = new JTextArea(5, 30);
            questionArea.setLineWrap(true);
            questionArea.setWrapStyleWord(true);
            JScrollPane questionScrollPane = new JScrollPane(questionArea);
            questionScrollPane.setBorder(BorderFactory.createTitledBorder("Question"));

            JTextArea answerArea = new JTextArea(5, 30);
            answerArea.setLineWrap(true);
            answerArea.setWrapStyleWord(true);
            JScrollPane answerScrollPane = new JScrollPane(answerArea);
            answerScrollPane.setBorder(BorderFactory.createTitledBorder("Answer"));

            cardCreationPanel.add(questionScrollPane, BorderLayout.NORTH);
            cardCreationPanel.add(answerScrollPane, BorderLayout.CENTER);

            // Show a dialog with custom buttons
            String[] options = {"Add & Continue", "Finish"};
            int result = JOptionPane.showOptionDialog(
                    frame, cardCreationPanel, "Create New Card",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]
            );

            String question = questionArea.getText().trim();
            String answer = answerArea.getText().trim();

            if (result == JOptionPane.CLOSED_OPTION) {
                break; // User hit 'X'
            }

            if (!question.isEmpty() && !answer.isEmpty()) {
                cardList.add(new Flashcard(question, answer));
            } else if (result != JOptionPane.CLOSED_OPTION) {
                // Warn if fields are empty, but don't exit loop
                JOptionPane.showMessageDialog(frame, "Question and Answer cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                continue;
            }

            if (result == 1) { // User clicked "Finish"
                break;
            }
            // If result is 0 ("Add & Continue"), loop repeats
        }

        if (!cardList.isEmpty()) {
            currentCardIndex = 0;
            displayCard();
        }
    }


    /**
     * Opens a JSON file and populates the linked list.
     */
    private void openFile() {
        if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            Gson gson = new Gson();

            try (Reader reader = new FileReader(selectedFile)) {

                // 1. Tell Gson to read the JSON into a simple Flashcard array
                Type cardListType = new TypeToken<Flashcard[]>() {}.getType();
                Flashcard[] tempArray = gson.fromJson(reader, cardListType);

                // 2. Clear our list
                cardList.clear();

                // 3. Populate our  list from the temporary array
                if (tempArray != null) {
                    for (Flashcard card : tempArray) {
                        cardList.add(card);
                    }
                }

                if (!cardList.isEmpty()) {
                    currentCardIndex = 0;
                    displayCard();
                } else {
                    JOptionPane.showMessageDialog(frame, "File is empty or invalid.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error reading file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Saves the current deck to a JSON file.
     */
    private void saveFile() {
        if (cardList.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "There are no cards to save.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (fileChooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            // Ensure .json extension
            if (!fileToSave.getName().toLowerCase().endsWith(".json")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".json");
            }

            // Use "PrettyPrinting" for readable JSON
            Gson gson = new GsonBuilder().setPrettyPrinting().create();

            try (Writer writer = new FileWriter(fileToSave)) {

                // 1. Convert our manual list to an array using our helper method
                // 2. Tell Gson to serialize that array to the file
                gson.toJson(cardList.toArray(), writer);

                JOptionPane.showMessageDialog(frame, "Deck saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, "Error saving file: " + ex.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Updates the UI labels to show the current card.
     */
    private void displayCard() {
        if (cardList.isEmpty() || currentCardIndex >= cardList.size()) {
            questionLabel.setText("Deck finished! Create or open a new one.");
            numberLabel.setText(" ");
            answerLabel.setVisible(false);
            revealButton.setEnabled(false);
            return;
        }

        revealButton.setEnabled(true);

        Flashcard currentCard = cardList.get(currentCardIndex);

        // Use <html> tags for automatic word-wrapping
        questionLabel.setText("<html><div style='text-align: center;'>" + currentCard.getQuestion() + "</div></html>");
        answerLabel.setText("<html><div style='text-align: center;'>" + currentCard.getAnswer() + "</div></html>");
        numberLabel.setText((currentCardIndex + 1) + " / " + cardList.size());

        answerLabel.setVisible(false);
        revealButton.setText("Show Answer");
    }

    /**
     * Handles clicks on the main "Show/Next" button.
     */
    private void handleButtonPress() {
        if (cardList.isEmpty()) return;

        // If we are showing the question
        if (revealButton.getText().equals("Show Answer")) {
            answerLabel.setVisible(true);
            revealButton.setText("Next Question");
        }
        // If we are showing the answer
        else {
            currentCardIndex++;

            // Check if we have more cards
            if (currentCardIndex < cardList.size()) {
                displayCard();
            }
            // End of deck
            else {
                questionLabel.setText("<html><div style='text-align: center;'>Deck complete!</div></html>");
                answerLabel.setVisible(false);
                revealButton.setEnabled(false);
                numberLabel.setText(" ");
            }
        }
    }

    /**
     * Applies styling and hover effects to the main button.
     */
    private void styleRevealButton() {
        revealButton.setFont(buttonFont);
        revealButton.setBackground(primaryColor);
        revealButton.setForeground(Color.WHITE);
        revealButton.setFocusPainted(false);
        revealButton.setBorderPainted(false);
        revealButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add hover effect
        revealButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                revealButton.setBackground(hoverColor);
            }
            public void mouseExited(MouseEvent evt) {
                revealButton.setBackground(primaryColor);
            }
        });
    }

    /**
     * Main application entry point.
     */
    public static void main(String[] args) {
        // Run the app on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(FlashcardApp::new);
    }
}
