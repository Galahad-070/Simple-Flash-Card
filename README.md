# Java Swing Flashcard Application

A simple, self-contained desktop flashcard application built with Java Swing. This app allows users to create new flashcard decks, load existing decks from `.json` files, and save their creations.

## Features

* **Load Decks:** Open and parse `.json` files containing flashcard questions and answers.
* **Create Decks:** A simple UI prompt allows you to create a new deck, one card at a time.
* **Save Decks:** Save your current deck of flashcards as a `.json` file.
* **Simple Study UI:** A clean interface to cycle through questions, reveal answers, and move to the next card.
* **Custom Data Structure:** Uses a custom-built `ManualLinkedList` (implemented as an inner class) to manage the card deck.

## Screenshot

![Screenshot of the Flashcard App](https://github.com/Galahad-070/Simple-Flash-Card/blob/main/Flashcard.png?raw=true)

## How to Run

This project uses the Google GSON library for JSON parsing. You must include the `gson-2.13.2.jar` file (or any other GSON version) in your project's classpath to compile and run.

### Option 1: Running in an IDE (e.g., IntelliJ IDEA, Eclipse)

1.  Create a new Java project.
2.  Add the `FlashcardApp.java` and `Flashcard.java` files to your project's `src` (source) folder.
3.  Add the `gson-2.13.2.jar` file as a project dependency (library).
    * **In IntelliJ:** Go to `File > Project Structure > Modules > Dependencies > + (Add) > JARs or directories...` and select the `gson-2.13.2.jar` file.
    * **In Eclipse:** Right-click the project > `Build Path > Configure Build Path... > Libraries` tab > `Add External JARs...` and select the `gson-2.13.2.jar` file.
4.  Run the `main` method in `FlashcardApp.java`.

### Option 2: Running from the Command Line

1.  Place `FlashcardApp.java`, `Flashcard.java`, and `gson-2.13.2.jar` in the same directory.
2.  **Compile:**
    * **Windows:** `javac -cp "gson-2.13.2.jar" *.java`
    * **macOS/Linux:** `javac -cp "gson-2.13.2.jar" *.java`
3.  **Run:**
    * **Windows:** `java -cp ".;gson-2.13.2.jar" FlashcardApp`
    * **macOS/Linux:** `java -cp ".:gson-2.13.2.jar" FlashcardApp`

## How to Use the App

1.  **Open:** Click the "Open" menu item to load a `.json` file. You can use the included `cards.json` as a sample.
2.  **New Deck:** Click "New Deck" to create your own cards. A dialog will pop up asking for a "Question" and "Answer". You can add as many as you like.
3.  **Study:**
    * The question will be displayed.
    * Click the **"Show Answer"** button to reveal the answer.
    * The button will change to **"Next Question"**. Click it to advance.
4.  **Save As:** Click "Save As..." to save your current deck (whether you loaded it or created it) to a new `.json` file.

## JSON File Format

The application expects a JSON file containing a single array of objects. Each object must have a `question` key and an `answer` key.

**Example (`cards.json`):**

```json
[
  {
    "question": "What command is used to see the current working directory in Linux?",
    "answer": "pwd"
  },
  {
    "question": "What is the Java Virtual Machine (JVM)?",
    "answer": "An abstract machine that enables a computer to run a Java program."
  },
  {
    "question": "In object-oriented programming, what is encapsulation?",
    "answer": "The bundling of data with the methods that operate on that data."
  }
]
