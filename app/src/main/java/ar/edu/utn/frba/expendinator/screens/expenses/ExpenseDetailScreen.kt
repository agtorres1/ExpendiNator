package ar.edu.utn.frba.expendinator.screens.expenses

import ar.edu.utn.frba.expendinator.utils.amountToText
import ar.edu.utn.frba.expendinator.utils.parseAmount
import ar.edu.utn.frba.expendinator.utils.cleanAmountInput
import ar.edu.utn.frba.expendinator.utils.AmountVisualTransformation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ar.edu.utn.frba.ExpendinatorApp.R
import ar.edu.utn.frba.expendinator.ui.components.*
import ar.edu.utn.frba.expendinator.ui.theme.*
import ar.edu.utn.frba.expendinator.models.Category


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    id: String,
    viewModel: ExpenseListViewModel,
    onBack: () -> Unit,
    onEditingChanged: (Boolean) -> Unit,
    setAppBarHandlers: (
        save: () -> Unit,
        cancel: () -> Unit,
        startEdit: () -> Unit,
        delete: () -> Unit
    ) -> Unit
) {
    val list by viewModel.uiState.collectAsState()
    val expense = remember(id, list) { viewModel.getById(id) }
    val categories = viewModel.categories

    if (expense == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    var isEditing by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isEditing) { onEditingChanged(isEditing) }

    var title by rememberSaveable { mutableStateOf(expense.title) }
    var amountText by rememberSaveable { mutableStateOf(amountToText(expense.amount)) }
    var selectedCategory by remember { mutableStateOf<Category?>(expense.category) }


    var showDeleteDialog by remember { mutableStateOf(false) }

    // readOnly evita la opacidad lavada de enabled=false
    val readOnly = !isEditing

    fun save() {
        val amount = parseAmount(amountText)
        if (title.isBlank() || amount == null || amount < 0) {
            return
        }

        viewModel.update(expense.copy(title = title.trim(), amount = amount, category = selectedCategory))
        isEditing = false
    }

    fun cancelEdit() {
        title = expense.title
        amountText = amountToText(expense.amount)
        selectedCategory = expense.category
        isEditing = false
    }

    fun startEdit() {
        isEditing = true
    }

    fun askDelete(){
        showDeleteDialog = true
    }

    LaunchedEffect(Unit) {
        setAppBarHandlers(::save, ::cancelEdit, ::startEdit, ::askDelete)
    }

    Column(
        modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpendiCard(Modifier.fillMaxWidth(), radius = 24.dp) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    colors = expendInputColors(),
                    shape = MaterialTheme.shapes.small,
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.nombre)) },
                    singleLine = true,
                    readOnly = readOnly,
                    enabled = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    colors = expendInputColors(),
                    shape = MaterialTheme.shapes.small,
                    value = amountText,
                    textStyle = ExpendiTheme.typography.amount,
                    onValueChange = { amountText = cleanAmountInput(it) },
                    visualTransformation = AmountVisualTransformation(),
                    label = { Text(stringResource(R.string.monto)) },
                    singleLine = true,
                    readOnly = readOnly,
                    enabled = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                var expanded by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { if (isEditing) expanded = !expanded }
                ) {
                    OutlinedTextField(
                        colors = expendInputColors(),
                        shape = MaterialTheme.shapes.small,
                        value = selectedCategory?.name ?: stringResource(R.string.sin_categoria),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.categoria)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        leadingIcon = {
                            // puntito de color
                            Box(
                                Modifier
                                    .size(16.dp)
                                    .background(
                                        color = ExpendiTheme.colors.category(selectedCategory?.color),
                                        shape = CircleShape
                                    )
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        enabled = true // dejamos true para que pueda abrir; controlamos con isEditing arriba
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        // Opción "Sin categoría"
                        DropdownMenuItem(
                            leadingIcon = {
                                Box(
                                    Modifier
                                        .size(14.dp)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                                )
                            },
                            text = { Text(stringResource(R.string.sin_categoria)) },
                            onClick = {
                                selectedCategory = null
                                expanded = false
                            },
                            enabled = isEditing
                        )

                        // Resto de categorías
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                leadingIcon = {
                                    Box(
                                        Modifier
                                            .size(14.dp)
                                            .background(ExpendiTheme.colors.category(cat.color), CircleShape)
                                    )
                                },
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCategory = cat
                                    expanded = false
                                },
                                enabled = isEditing
                            )
                        }
                    }
                }

                if (isEditing) {
                    PrimaryButton(stringResource(R.string.guardar_cambios), { save() }, Modifier.fillMaxWidth())
                }
            }
        }
    }


    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.eliminar_gasto)) },
            text = { Text(stringResource(R.string.seguro_quiere_eliminar_gasto)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(expense.id)
                        showDeleteDialog = false
                    }
                ) { Text(stringResource(R.string.borrar)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) { Text(stringResource(R.string.cancelar)) }
            }
        )
    }
}
