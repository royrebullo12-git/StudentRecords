package com.example.studentrecords.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@Composable
fun EditStudentScreen(viewModel: StudentViewModel, studentId: Int, onDone: () -> Unit) {
    var student by remember { mutableStateOf<Student?>(null) }
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    LaunchedEffect(studentId) {
        val s = viewModel.getStudent(studentId)
        if (s != null) {
            student = s
            name = s.name
            course = s.course
            year = s.yearLevel.toString()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Edit Student", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(value = name, onValueChange = { name = it },
            label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = course, onValueChange = { course = it },
            label = { Text("Course") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = year, onValueChange = { year = it },
            label = { Text("Year level") }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

        error?.let { Text(it, color = Color.Red) }

        Button(onClick = {
            val message = validateStudent(name, course, year)
            if (message != null) {
                error = message
            } else {
                student?.let {
                    viewModel.updateStudent(
                        it.copy(name = name.trim(), course = course.trim(), yearLevel = year.toInt())
                    )
                }
                onDone()
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Save") }

        OutlinedButton(onClick = { showDelete = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Delete", color = Color.Red)
        }
        TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }

    if (showDelete) {
        DeleteConfirmDialog(
            studentName = name,
            onConfirm = {
                student?.let { viewModel.deleteStudent(it) }
                showDelete = false
                onDone()
            },
            onDismiss = { showDelete = false }
        )
    }
}