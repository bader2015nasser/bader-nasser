package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.RecurringExpenseEntity
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.theme.HesabTheme

@Composable
fun RecurringBillsDialog(
    recurringExpenses: List<RecurringExpenseEntity>,
    expenseCategories: List<String>,
    currency: String,
    onSaveRecurring: (
        editingId: String?,
        title: String,
        category: String,
        amountRaw: String,
        dayRaw: String,
        isActive: Boolean
    ) -> Boolean,
    onToggleActive: (String, Boolean) -> Unit,
    onDeleteRecurring: (String) -> Unit,
    onPostNow: (RecurringExpenseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val currentMonth = remember { FormatUtils.todayISO().take(7) }

    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(expenseCategories.firstOrNull() ?: "أخرى") }
    var amount by remember { mutableStateOf("") }
    var dayOfMonth by remember { mutableStateOf("1") }
    var isActive by remember { mutableStateOf(true) }

    fun resetForm() {
        editingId = null
        title = ""
        category = expenseCategories.firstOrNull() ?: "أخرى"
        amount = ""
        dayOfMonth = "1"
        isActive = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = hc.card,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EventRepeat,
                    contentDescription = null,
                    tint = hc.gold
                )
                Text(
                    text = str.recurringBillsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = hc.textPrimary
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = hc.surfaceElevated,
                        border = BorderStroke(1.dp, hc.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (editingId != null) str.editRecurringBill else str.addRecurringBill,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = hc.gold
                            )
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text(str.billTitleRequired) },
                                placeholder = { Text(str.billTitlePlaceholder) },
                                textStyle = MaterialTheme.typography.bodyLarge,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("recurring_title_input")
                            )
                            DropdownSelector(
                                label = str.categoryLabel,
                                items = expenseCategories,
                                selectedItem = category.takeIf { it in expenseCategories } ?: expenseCategories.firstOrNull(),
                                itemLabel = FormatUtils::expenseCategoryDisplay,
                                onItemSelected = { category = it }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = amount,
                                    onValueChange = { amount = it },
                                    label = { Text(str.amountRequired) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("recurring_amount_input")
                                )
                                OutlinedTextField(
                                    value = dayOfMonth,
                                    onValueChange = { if (it.length <= 2) dayOfMonth = it },
                                    label = { Text(str.billDayOfMonthLabel) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(str.billActiveLabel, style = MaterialTheme.typography.bodySmall, color = hc.textPrimary)
                                Switch(
                                    checked = isActive,
                                    onCheckedChange = { isActive = it }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (onSaveRecurring(editingId, title, category, amount, dayOfMonth, isActive)) {
                                            resetForm()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = hc.gold,
                                        contentColor = hc.onGold
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_recurring_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (editingId != null) str.saveChanges else str.save,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (editingId != null) {
                                    OutlinedButton(
                                        onClick = { resetForm() },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(str.cancel)
                                    }
                                }
                            }
                        }
                    }
                }

                if (recurringExpenses.isEmpty()) {
                    item {
                        EmptyStateBox(
                            icon = Icons.Rounded.EventRepeat,
                            message = str.noRecurringBills
                        )
                    }
                } else {
                    items(recurringExpenses, key = { it.id }) { item ->
                        val isPostedThisMonth = item.lastPostedMonth == currentMonth
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = hc.surfaceElevated,
                            border = BorderStroke(1.dp, hc.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = hc.textPrimary
                                        )
                                        Text(
                                            text = "${FormatUtils.expenseCategoryDisplay(item.category)} · ${FormatUtils.money(item.amount, currency)} · #${item.dayOfMonth}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = hc.textSecondary
                                        )
                                    }
                                    Switch(
                                        checked = item.isActive,
                                        onCheckedChange = { onToggleActive(item.id, it) }
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadgePill(
                                        text = if (isPostedThisMonth) str.billPostedThisMonth else str.billPendingThisMonth,
                                        containerColor = if (isPostedThisMonth) hc.greenBadgeBg else hc.goldBadgeBg,
                                        contentColor = if (isPostedThisMonth) hc.green else hc.gold,
                                        borderColor = if (isPostedThisMonth) hc.greenBadgeBorder else hc.goldBadgeBorder
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!isPostedThisMonth && item.isActive) {
                                            FilledTonalButton(
                                                onClick = { onPostNow(item) },
                                                colors = ButtonDefaults.filledTonalButtonColors(
                                                    containerColor = hc.greenBadgeBg,
                                                    contentColor = hc.green
                                                ),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.heightIn(min = 40.dp)
                                            ) {
                                                Text(str.postNow, style = MaterialTheme.typography.labelSmall)
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                editingId = item.id
                                                title = item.title
                                                category = item.category
                                                amount = FormatUtils.formatInputNumber(item.amount)
                                                dayOfMonth = item.dayOfMonth.toString()
                                                isActive = item.isActive
                                            },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = str.edit, tint = hc.gold, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { onDeleteRecurring(item.id) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = str.delete,
                                                tint = hc.red,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = hc.gold, contentColor = hc.onGold),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(str.close, fontWeight = FontWeight.Bold)
            }
        }
    )
}
