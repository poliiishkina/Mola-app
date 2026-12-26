package ru.example.mola

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader
import android.content.Intent

class QuizActivity : AppCompatActivity() {

    private val questionList = mutableListOf<Question>()

    private var currentIndex = 0
    private var score = 0

    private lateinit var tvQuestionProgress: TextView
    private lateinit var tvQuestion: TextView
    private lateinit var answerButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        tvQuestionProgress = findViewById(R.id.tvQuestionProgress)
        tvQuestion = findViewById(R.id.tvQuestion)

        answerButtons = listOf(
            findViewById(R.id.btnAnswer1),
            findViewById(R.id.btnAnswer2),
            findViewById(R.id.btnAnswer3),
            findViewById(R.id.btnAnswer4)
        )

        loadQuestionsFromAssets()

        if (questionList.isEmpty()) {
            Toast.makeText(
                this,
                "Вопросы не найдены",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        showQuestion()

        answerButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                handleAnswer(index)
            }
        }
    }

    private fun loadQuestionsFromAssets() {
        questionList.clear()

        BufferedReader(
            InputStreamReader(
                assets.open("questions.txt"),
                Charsets.UTF_8
            )
        ).use { reader ->

            var line = reader.readLine()

            while (line != null) {
                val parts = line.split("|").map { it.trim() }

                if (parts.size == 6) {
                    val correctIndex = parts[5].toIntOrNull()

                    if (correctIndex != null && correctIndex in 0..3) {
                        questionList.add(
                            Question(
                                questionText = parts[0],
                                options = parts.subList(1, 5),
                                correctIndex = correctIndex
                            )
                        )
                    }
                }

                line = reader.readLine()
            }
        }
    }

    private fun showQuestion() {
        val item = questionList[currentIndex]

        tvQuestionProgress.text =
            "Вопрос ${currentIndex + 1} из ${questionList.size}"

        tvQuestion.text = item.questionText

        answerButtons.forEachIndexed { index, button ->
            button.text = item.options[index]
        }
    }

    private fun handleAnswer(selectedIndex: Int) {
        val currentQuestion = questionList[currentIndex]

        if (selectedIndex == currentQuestion.correctIndex) {
            score++
            Toast.makeText(this, "Верно!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Неверно", Toast.LENGTH_SHORT).show()
        }

        currentIndex++

        if (currentIndex < questionList.size) {
            showQuestion()
        } else {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("score", score)
            intent.putExtra("totalQuestions", questionList.size)
            startActivity(intent)
            finish()
        }
    }
}