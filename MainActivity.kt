package com.svet.ochka

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.app.AlertDialog
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

private var questions = mutableListOf<QuestionModel>()
private var currentIndex = 0
private var score = 0

override fun onCreate(savedInstanceState: Bundle?) {
super.onCreate(savedInstanceState)
setContentView(R.layout.activity_main)

val tvTheme = findViewById<TextView>(R.id.tvTheme)
val tvQuestion = findViewById<TextView>(R.id.tvQuestion)
val etAnswer = findViewById<EditText>(R.id.etAnswer)
val btnSubmit = findViewById<Button>(R.id.btnSubmit)

// Ручной разбор JSON
try {
val jsonString = assets.open("questions.json").bufferedReader().use { it.readText() }
val jsonArray = JSONArray(jsonString)

for (i in 0 until jsonArray.length()) {
val obj = jsonArray.getJSONObject(i)
val keys = mutableListOf<String>()
val keyArray = obj.getJSONArray("key_phrases")
for (j in 0 until keyArray.length()) {
keys.add(keyArray.getString(j))
}

questions.add(QuestionModel(
obj.getInt("id"),
obj.getString("theme"),
obj.getString("question"),
keys,
obj.getInt("required_count"),
obj.getString("explanation")
))
}
updateUI(tvTheme, tvQuestion)
} catch (e: Exception) {
tvQuestion.text = "Ошибка данных: ${e.message}"
}

btnSubmit.setOnClickListener {
if (questions.isEmpty()) return@setOnClickListener

val currentQ = questions[currentIndex]
val userAnswer = etAnswer.text.toString().lowercase()

val matches = currentQ.keyPhrases.count { userAnswer.contains(it.lowercase()) }

if (matches >= currentQ.requiredCount) score++

if (currentIndex < questions.size - 1) {
currentIndex++
updateUI(tvTheme, tvQuestion)
etAnswer.text.clear()
} else {
showResults()
}
}
}

private fun updateUI(t: TextView, q: TextView) {
val item = questions[currentIndex]
t.text = "${item.theme} (${currentIndex + 1}/${questions.size})"
q.text = item.question
}

private fun showResults() {
AlertDialog.Builder(this)
.setTitle("Результат")
.setMessage("Верно отвечено: $score из ${questions.size}")
.setPositiveButton("Заново") { _, _ -> recreate() }
.show()
}
}