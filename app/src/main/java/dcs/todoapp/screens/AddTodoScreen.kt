package dcs.todoapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dcs.todoapp.model.viewmodel.TodoState
import dcs.todoapp.model.viewmodel.TodoViewModel
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoScreen(
    todoViewModel: TodoViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    val context = LocalContext.current
    var description by remember { mutableStateOf("") }
    val todoState by todoViewModel.todoState.collectAsState()
    val scope = rememberCoroutineScope()

    // Handle success - navigate back
    LaunchedEffect(key1 = todoState) {
        if (todoState is TodoState.Success) {
            todoViewModel.resetTodoState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Add New Todo") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Todo Description") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = todoState is TodoState.Error,
                supportingText = {
                    if (todoState is TodoState.Error) {
                        Text(text = (todoState as TodoState.Error).message)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (description.isNotBlank()) {
                        todoViewModel.createTodo(description, context)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = description.isNotBlank() && todoState !is TodoState.Loading
            ) {
                if (todoState is TodoState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Add Todo")
                }
            }

            // Show success message briefly
            if (todoState is TodoState.Success) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = (todoState as TodoState.Success).message,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // Show auth error with login button
            if (todoState is TodoState.Error) {
                val errorState = todoState as TodoState.Error

                if (errorState.isAuthError) {
                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = errorState.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    val localPreferences = LocalPreferences(context)
                                    localPreferences.clearUserData()
                                    onNavigateToSignIn()
                                }
                            }
                        ) {
                            Text("Login Again")
                        }
                    }
                }
            }
        }
    }
}