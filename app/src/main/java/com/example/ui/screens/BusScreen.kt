package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.state.toBengaliDigits
import com.example.util.ExportUtils
import java.util.Calendar

private data class BusWave(val key: String, val en: String, val bn: String)

private val BUS_WAVES = listOf(
    BusWave("all", "All Waves", "সব ট্রিপ"),
    BusWave("morning", "Morning", "সকাল"),
    BusWave("noon", "1:10 PM", "১:১০"),
    BusWave("afternoon", "4:20 PM", "৪:২০"),
    BusWave("late-afternoon", "5:10–5:40", "৫:১০–৫:৪০"),
    BusWave("evening", "7:10–8:10", "৭:১০–৮:১০")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val cal = remember(uiState.nowMillis) {
        Calendar.getInstance().apply { timeInMillis = uiState.nowMillis }
    }
    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    val homeStop = uiState.prefs.homeBusStop
    var stopMenuExpanded by remember { mutableStateOf(false) }
    var dirFilter by remember { mutableStateOf("all") } // all, to-campus, from-campus
    var waveFilter by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }

    val filteredTrips = remember(homeStop, dirFilter, waveFilter, query, uiState.prefs.pinnedBusIds) {
        val q = query.trim().lowercase()
        StaticDatasets.BUS_TRIPS.filter { trip ->
            val matchStop = homeStop.isBlank() || trip.etas.any { it.stop == homeStop }
            val matchDir = dirFilter == "all" || trip.dir == dirFilter
            val matchWave = waveFilter == "all" || trip.slotKey == waveFilter
            val matchQ = q.isBlank() ||
                trip.bus.lowercase().contains(q) ||
                trip.driver.lowercase().contains(q) ||
                trip.stops.any { s ->
                    s.lowercase().contains(q) || (StaticDatasets.BUS_STOPS[s]?.bn?.contains(q) == true)
                }
            matchStop && matchDir && matchWave && matchQ
        }.sortedWith(
            compareByDescending<com.example.data.model.BusTrip> { it.id in uiState.prefs.pinnedBusIds }
                .thenBy { it.minsFromMidnight }
        )
    }

    val nextToCampus = remember(nowMins, homeStop) {
        StaticDatasets.BUS_TRIPS.filter { t ->
            t.dir == "to-campus" && (homeStop.isBlank() || t.etas.any { it.stop == homeStop })
        }.mapNotNull { t ->
            val eta = if (homeStop.isBlank()) t.minsFromMidnight
            else t.etas.firstOrNull { it.stop == homeStop }?.minsFromMidnight ?: return@mapNotNull null
            if (eta >= nowMins) t to eta else null
        }.minByOrNull { it.second }
    }

    val nextFromCampus = remember(nowMins, homeStop) {
        StaticDatasets.BUS_TRIPS.filter { t ->
            t.dir == "from-campus" && (homeStop.isBlank() || t.etas.any { it.stop == homeStop })
        }.mapNotNull { t ->
            if (t.minsFromMidnight >= nowMins) t to t.minsFromMidnight else null
        }.minByOrNull { it.second }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (uiState.busNotice?.active == true && uiState.busNotice.bannerTitle.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(uiState.busNotice.bannerTitle, fontWeight = FontWeight.Bold)
                                if (uiState.busNotice.bannerBody.isNotBlank()) {
                                    Text(uiState.busNotice.bannerBody, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.t("SUST Student Bus", "শাবিপ্রবি ছাত্র-ছাত্রী বাস"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.t("36 daily trips · 22 city stops", "দৈনিক ৩৬টি ট্রিপ · ২২টি স্টপ"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            ExportUtils.exportAndShareBusSchedulePng(context, filteredTrips, homeStop)
                        },
                        modifier = Modifier.testTag("export_bus_png_btn")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PNG")
                    }
                }
            }

            // Home Stop Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = stopMenuExpanded,
                    onExpandedChange = { stopMenuExpanded = it }
                ) {
                    val stopDisplay = if (homeStop.isBlank()) {
                        uiState.t("All Stops (Select your boarding stop)", "সব স্টপ (আপনার বাস স্টপ বেছে নিন)")
                    } else {
                        val info = StaticDatasets.BUS_STOPS[homeStop]
                        if (info != null) "${info.en} (${info.bn})" else homeStop
                    }
                    OutlinedTextField(
                        value = stopDisplay,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(uiState.t("My Bus Stop", "আমার বাস স্টপ")) },
                        leadingIcon = { Icon(Icons.Outlined.Place, contentDescription = null) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stopMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable, enabled = true)
                            .fillMaxWidth()
                            .testTag("bus_stop_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = stopMenuExpanded,
                        onDismissRequest = { stopMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(uiState.t("All Stops", "সব স্টপ")) },
                            onClick = {
                                viewModel.setHomeBusStop("")
                                stopMenuExpanded = false
                            }
                        )
                        StaticDatasets.STOP_OPTIONS.forEach { stopKey ->
                            val info = StaticDatasets.BUS_STOPS[stopKey]
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text("${info?.en ?: stopKey} (${info?.bn ?: ""})", fontWeight = FontWeight.Medium)
                                        if (!info?.landmark.isNullOrBlank()) {
                                            Text(
                                                info.landmark,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    viewModel.setHomeBusStop(stopKey)
                                    stopMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Live Next To/From Campus summary cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ElevatedCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = uiState.t("NEXT TO CAMPUS", "ক্যাম্পাসমুখী পরবর্তী"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            if (nextToCampus != null) {
                                val (trip, eta) = nextToCampus
                                Text(formatHm12(eta), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = uiState.t("In ${formatDuration(eta - nowMins)}", "${toBengaliDigits((eta - nowMins).toString())} মি পর"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(trip.driver, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else {
                                Text(uiState.t("No trips remaining", "আজ আর ট্রিপ নেই"), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    ElevatedCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = uiState.t("NEXT FROM CAMPUS", "ক্যাম্পাস থেকে পরবর্তী"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            if (nextFromCampus != null) {
                                val (trip, eta) = nextFromCampus
                                Text(formatHm12(eta), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = uiState.t("In ${formatDuration(eta - nowMins)}", "${toBengaliDigits((eta - nowMins).toString())} মি পর"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text(trip.driver, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            } else {
                                Text(uiState.t("No trips remaining", "আজ আর ট্রিপ নেই"), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Search & Direction / Wave filters
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(uiState.t("Search stop, driver, bus no…", "স্টপ, চালক বা বাস খুঁজুন…")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bus_search_input")
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = dirFilter == "all",
                        onClick = { dirFilter = "all" },
                        label = { Text(uiState.t("All", "সব")) }
                    )
                    FilterChip(
                        selected = dirFilter == "to-campus",
                        onClick = { dirFilter = "to-campus" },
                        label = { Text(uiState.t("To Campus", "ক্যাম্পাসে")) }
                    )
                    FilterChip(
                        selected = dirFilter == "from-campus",
                        onClick = { dirFilter = "from-campus" },
                        label = { Text(uiState.t("From Campus", "শহরে")) }
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BUS_WAVES) { wave ->
                        FilterChip(
                            selected = waveFilter == wave.key,
                            onClick = { waveFilter = wave.key },
                            label = { Text(uiState.t(wave.en, wave.bn)) }
                        )
                    }
                }
            }

            // Trip Cards
            items(filteredTrips, key = { it.id }) { trip ->
                val isPinned = trip.id in uiState.prefs.pinnedBusIds
                val stopEta = if (homeStop.isNotBlank()) trip.etas.firstOrNull { it.stop == homeStop }?.minsFromMidnight else null
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bus_trip_${trip.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (trip.dir == "to-campus") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.DirectionsBus, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = uiState.t(trip.timeLabel, trip.timeBn),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trip.bus, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${trip.driver} · ${if (trip.dir == "to-campus") uiState.t("To Campus", "ক্যাম্পাসমুখী") else uiState.t("From Campus", "শহরমুখী")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewModel.togglePinBusTrip(trip.id) }) {
                                Icon(
                                    imageVector = if (isPinned) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = uiState.t("Pin route", "রুট পিন করুন"),
                                    tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                val routeStr = trip.stops.joinToString(" → ") { s -> StaticDatasets.BUS_STOPS[s]?.en ?: s }
                                ExportUtils.shareText(
                                    context,
                                    "SUST Bus · ${trip.timeLabel}",
                                    "${trip.bus} (${trip.driver})\n$routeStr"
                                )
                            }) {
                                Icon(Icons.Outlined.Share, contentDescription = uiState.t("Share route", "রুট শেয়ার"))
                            }
                        }

                        if (stopEta != null) {
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = uiState.t(
                                        "Est. arrival at $homeStop: ${formatHm12(stopEta)}",
                                        "$homeStop স্টপে আনুমানিক সময়: ${formatHm12(stopEta)}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        val routeLine = trip.etas.joinToString(" → ") { eta ->
                            val label = if (uiState.isBn) StaticDatasets.BUS_STOPS[eta.stop]?.bn ?: eta.stop
                            else StaticDatasets.BUS_STOPS[eta.stop]?.en ?: eta.stop
                            "$label (${formatHm12(eta.minsFromMidnight)})"
                        }
                        Text(
                            text = routeLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
