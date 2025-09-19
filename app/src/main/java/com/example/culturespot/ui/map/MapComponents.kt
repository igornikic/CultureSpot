package com.example.culturespot.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.culturespot.data.model.Review
import com.example.culturespot.data.model.Spot
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SpotListItem(spot: Spot, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(spot.name) },
        supportingContent = { Text("${spot.type} • ${spot.authorName ?: "Nepoznato"}") },
        leadingContent = {
            spot.photoUrl?.let { url ->
                AsyncImage(model = url, contentDescription = "slika", modifier = Modifier.size(56.dp))
            } ?: Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(spot.name.firstOrNull()?.uppercase() ?: "S")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .clickable { onClick() }
    )
}

@Composable
fun ReviewItem(review: Review) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(review.username, style = MaterialTheme.typography.titleSmall)
            RatingBarDisplay(rating = review.rating)
        }
        if (review.comment.isNotBlank()) {
            Text(review.comment, style = MaterialTheme.typography.bodySmall)
        }

        review.photoUrl?.let { url ->
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = url,
                contentDescription = "Slika recenzije",
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 250.dp)
                    .padding(4.dp),
            )
        }

        Text(
            review.createdAt.toDate().toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RatingBarDisplay(rating: Int, max: Int = 5) {
    Row {
        for (i in 1..max) {
            Icon(
                imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun RatingBarInput(
    rating: Int,
    max: Int = 5,
    onRatingChanged: ((Int) -> Unit)? = null
) {
    Row {
        for (i in 1..max) {
            Icon(
                imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                contentDescription = "Ocena $i",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(32.dp)
                    .padding(2.dp)
                    .let {
                        if (onRatingChanged != null) {
                            it.clickable { onRatingChanged(i) }
                        } else it
                    }
            )
        }
    }
}

@Composable
fun SpotFilterDialog(
    filter: SpotFilter,
    onDismiss: () -> Unit,
    onApply: (SpotFilter) -> Unit
) {
    var author by remember { mutableStateOf(filter.authorUsername ?: "") }
    var name by remember { mutableStateOf(filter.name ?: "") }
    var searchText by remember { mutableStateOf(filter.searchText) }
    var maxDistance by remember { mutableStateOf(filter.maxDistanceMeters?.toString() ?: "") }

    var startDate by remember { mutableStateOf(filter.startDate) }
    var endDate by remember { mutableStateOf(filter.endDate) }
    var lastInteractionStart by remember { mutableStateOf(filter.lastInteractionStart) }
    var lastInteractionEnd by remember { mutableStateOf(filter.lastInteractionEnd) }

    var showCreatedRange by remember { mutableStateOf(false) }
    var showInteractionRange by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .clickable(enabled = false) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Filter",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Autor username") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ime spota") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Pretraga po nazivu/opisu/tipu") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { showCreatedRange = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Kreirano: " +
                                (startDate?.let { millisToDate(it) } ?: "od") +
                                " - " +
                                (endDate?.let { millisToDate(it) } ?: "do")
                    )
                }

                // Interakcija range
                Button(
                    onClick = { showInteractionRange = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Interakcija: " +
                                (lastInteractionStart?.let { millisToDate(it) } ?: "od") +
                                " - " +
                                (lastInteractionEnd?.let { millisToDate(it) } ?: "do")
                    )
                }

                OutlinedTextField(
                    value = maxDistance,
                    onValueChange = { maxDistance = it },
                    label = { Text("Maksimalna udaljenost (m)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = {
                        onApply(
                            filter.copy(
                                authorUsername = author.ifBlank { null },
                                name = name.ifBlank { null },
                                searchText = searchText,
                                startDate = startDate,
                                endDate = endDate,
                                lastInteractionStart = lastInteractionStart,
                                lastInteractionEnd = lastInteractionEnd,
                                maxDistanceMeters = maxDistance.toDoubleOrNull()
                            )
                        )
                        onDismiss()
                    }) { Text("Primeni") }

                    OutlinedButton(onClick = {
                        author = ""
                        name = ""
                        searchText = ""
                        maxDistance = ""
                        startDate = null
                        endDate = null
                        lastInteractionStart = null
                        lastInteractionEnd = null

                        onApply(SpotFilter())
                        onDismiss()
                    }) { Text("Resetuj") }

                    OutlinedButton(onClick = onDismiss) { Text("Otkaži") }
                }
            }
        }
    }

    if (showCreatedRange) {
        DateRangePickerModal(
            title = "Odaberite opseg kreiranja",
            initialStart = startDate,
            initialEnd = endDate,
            onDateRangeSelected = { (s, e) ->
                startDate = s
                endDate = e
            },
            onDismiss = { showCreatedRange = false }
        )
    }

    if (showInteractionRange) {
        DateRangePickerModal(
            title = "Odaberite opseg interakcije",
            initialStart = lastInteractionStart,
            initialEnd = lastInteractionEnd,
            onDateRangeSelected = { (s, e) ->
                lastInteractionStart = s
                lastInteractionEnd = e
            },
            onDismiss = { showInteractionRange = false }
        )
    }
}

fun millisToDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    return sdf.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangePickerModal(
    title: String,
    initialStart: Long?,
    initialEnd: Long?,
    onDateRangeSelected: (Pair<Long?, Long?>) -> Unit,
    onDismiss: () -> Unit
) {
    val dateRangePickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStart,
        initialSelectedEndDateMillis = initialEnd
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateRangeSelected(
                        Pair(
                            dateRangePickerState.selectedStartDateMillis,
                            dateRangePickerState.selectedEndDateMillis
                        )
                    )
                    onDismiss()
                }
            ) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DateRangePicker(
            state = dateRangePickerState,
            title = { Text(title) },
            showModeToggle = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .padding(16.dp)
        )
    }
}