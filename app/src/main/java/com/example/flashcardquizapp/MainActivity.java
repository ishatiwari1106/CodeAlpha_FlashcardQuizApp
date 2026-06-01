package com.example.flashcardquizapp;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView questionText, answerText;
    private Button showAnswerBtn, nextBtn, prevBtn, addBtn, editBtn, deleteBtn;

    private ArrayList<Flashcard> flashcards;
    private int currentIndex = 0;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        questionText = findViewById(R.id.questionText);
        answerText = findViewById(R.id.answerText);
        showAnswerBtn = findViewById(R.id.showAnswerBtn);
        nextBtn = findViewById(R.id.nextBtn);
        prevBtn = findViewById(R.id.prevBtn);
        addBtn = findViewById(R.id.addBtn);
        editBtn = findViewById(R.id.editBtn);
        deleteBtn = findViewById(R.id.deleteBtn);

        flashcards = new ArrayList<>();
        requestQueue = Volley.newRequestQueue(this);

        // Add initial default cards to prevent crash
        flashcards.add(new Flashcard("Welcome!", "Loading computer science questions from the cloud..."));

        displayFlashcard();

        // Auto-load from API on startup
        fetchQuizData();

        // Listeners
        showAnswerBtn.setOnClickListener(v -> {
            if (!flashcards.isEmpty() && currentIndex < flashcards.size()) {
                answerText.setText(flashcards.get(currentIndex).getAnswer());
            }
        });

        nextBtn.setOnClickListener(v -> {
            if (flashcards.isEmpty()) return;
            if (currentIndex < flashcards.size() - 1) {
                currentIndex++;
            } else {
                currentIndex = 0; // Loop back
            }
            displayFlashcard();
        });

        prevBtn.setOnClickListener(v -> {
            if (flashcards.isEmpty()) return;
            if (currentIndex > 0) {
                currentIndex--;
            } else {
                currentIndex = flashcards.size() - 1; // Loop to end
            }
            displayFlashcard();
        });

        addBtn.setOnClickListener(v -> showAddDialog());
        editBtn.setOnClickListener(v -> showEditDialog());
        deleteBtn.setOnClickListener(v -> deleteFlashcard());
    }

    private void displayFlashcard() {
        if (flashcards == null || flashcards.isEmpty()) {
            questionText.setText("No flashcards available.");
            answerText.setText("");
            return;
        }

        if (currentIndex < 0 || currentIndex >= flashcards.size()) {
            currentIndex = 0;
        }

        questionText.setText(flashcards.get(currentIndex).getQuestion());
        answerText.setText("");
    }

    private void fetchQuizData() {
        // Open Trivia Database - Computer Science Category
        String url = "https://opentdb.com/api.php?amount=50&category=18&type=multiple";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        if (results.length() > 0) {
                            flashcards.clear();
                            for (int i = 0; i < results.length(); i++) {
                                JSONObject obj = results.getJSONObject(i);
                                String q = obj.getString("question");
                                String a = obj.getString("correct_answer");

                                String question, answer;
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                    question = Html.fromHtml(q, Html.FROM_HTML_MODE_LEGACY).toString();
                                    answer = Html.fromHtml(a, Html.FROM_HTML_MODE_LEGACY).toString();
                                } else {
                                    question = Html.fromHtml(q).toString();
                                    answer = Html.fromHtml(a).toString();
                                }
                                flashcards.add(new Flashcard(question, answer));
                            }
                            currentIndex = 0;
                            displayFlashcard();
                            Toast.makeText(MainActivity.this, "Quiz loaded!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Data parsing error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(MainActivity.this, "Network error: Could not load cloud quiz", Toast.LENGTH_LONG).show();
                }
        );

        requestQueue.add(request);
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_layout, null);
        TextInputEditText questionInput = view.findViewById(R.id.questionInput);
        TextInputEditText answerInput = view.findViewById(R.id.answerInput);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add Flashcard")
                .setView(view)
                .setPositiveButton("Add", (dialog, which) -> {
                    String question = questionInput.getText().toString().trim();
                    String answer = answerInput.getText().toString().trim();

                    if (!question.isEmpty() && !answer.isEmpty()) {
                        flashcards.add(new Flashcard(question, answer));
                        currentIndex = flashcards.size() - 1;
                        displayFlashcard();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showEditDialog() {
        if (flashcards.isEmpty()) return;

        View view = getLayoutInflater().inflate(R.layout.dialog_layout, null);
        TextInputEditText questionInput = view.findViewById(R.id.questionInput);
        TextInputEditText answerInput = view.findViewById(R.id.answerInput);

        questionInput.setText(flashcards.get(currentIndex).getQuestion());
        answerInput.setText(flashcards.get(currentIndex).getAnswer());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Flashcard")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String question = questionInput.getText().toString().trim();
                    String answer = answerInput.getText().toString().trim();

                    if (!question.isEmpty() && !answer.isEmpty()) {
                        flashcards.get(currentIndex).setQuestion(question);
                        flashcards.get(currentIndex).setAnswer(answer);
                        displayFlashcard();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFlashcard() {
        if (!flashcards.isEmpty()) {
            flashcards.remove(currentIndex);
            if (currentIndex >= flashcards.size() && !flashcards.isEmpty()) {
                currentIndex = flashcards.size() - 1;
            }
            displayFlashcard();
        }
    }
}