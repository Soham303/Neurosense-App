package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.SpecialistPlace
import com.example.ui.theme.BrandPurpleEnd
import com.example.ui.theme.BrandPurpleStart
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ClinicalBlue
import com.example.ui.theme.ClinicalCyan
import com.example.ui.theme.HealthyBg
import com.example.ui.theme.HealthyText
import com.example.ui.theme.HighRiskRed
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.google.android.gms.location.LocationServices
import java.util.Locale
import kotlin.math.hypot

@Composable
fun NearbySpecialistsMapSection(
    userLat: Double,
    userLon: Double,
    locationLabel: String,
    specialists: List<SpecialistPlace>,
    selectedSpecialist: SpecialistPlace?,
    isLoading: Boolean,
    onLocationUpdated: (Double, Double, String) -> Unit,
    onSelectSpecialist: (SpecialistPlace) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            fetchDeviceGpsLocation(context, onLocationUpdated)
        } else {
            onLocationUpdated(userLat, userLon, "Default Regional Center")
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            fetchDeviceGpsLocation(context, onLocationUpdated)
        } else if (specialists.isEmpty()) {
            onLocationUpdated(userLat, userLon, locationLabel)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_specialists_map_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color(0xFFE9D5FF))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF3E8FF),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = BrandPurpleStart,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Nearby Neurologists & Specialists",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Within 30 km • $locationLabel (${String.format(Locale.US, "%.4f, %.4f", userLat, userLon)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate500
                        )
                    }
                }

                if (!hasLocationPermission) {
                    FilledTonalButton(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier.testTag("enable_gps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Use GPS",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use GPS", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Radar & Coordinate Map Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFEFF6FF))
                    .testTag("interactive_specialists_map")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(specialists, userLat, userLon) {
                            detectTapGestures { tapOffset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val scale = minOf(size.width, size.height) * 3.1f
                                var closest: SpecialistPlace? = null
                                var minDist = 48.dp.toPx()
                                specialists.forEach { place ->
                                    val px = cx + ((place.lon - userLon).toFloat() * scale)
                                    val py = cy - ((place.lat - userLat).toFloat() * scale)
                                    val d = hypot(tapOffset.x - px, tapOffset.y - py)
                                    if (d < minDist) {
                                        minDist = d
                                        closest = place
                                    }
                                }
                                closest?.let { onSelectSpecialist(it) }
                            }
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val gridStep = 28.dp.toPx()

                    // Map street grid lines
                    var gx = 0f
                    while (gx < size.width) {
                        drawLine(
                            color = Color(0xFFDBEAFE),
                            start = Offset(gx, 0f),
                            end = Offset(gx, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        gx += gridStep
                    }
                    var gy = 0f
                    while (gy < size.height) {
                        drawLine(
                            color = Color(0xFFDBEAFE),
                            start = Offset(0f, gy),
                            end = Offset(size.width, gy),
                            strokeWidth = 1.dp.toPx()
                        )
                        gy += gridStep
                    }

                    // 10km, 20km, 30km concentric distance rings
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    listOf(0.28f, 0.56f, 0.85f).forEach { factor ->
                        drawCircle(
                            color = ClinicalBlue.copy(alpha = 0.25f),
                            radius = (minOf(size.width, size.height) / 2f) * factor,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.5.dp.toPx(), pathEffect = dashEffect)
                        )
                    }

                    // Specialist Pins
                    val scale = minOf(size.width, size.height) * 3.1f
                    specialists.forEach { place ->
                        val px = (cx + ((place.lon - userLon).toFloat() * scale)).coerceIn(24f, size.width - 24f)
                        val py = (cy - ((place.lat - userLat).toFloat() * scale)).coerceIn(24f, size.height - 24f)
                        val isSelected = selectedSpecialist?.name == place.name
                        val pinColor = when (place.type.lowercase()) {
                            "neurologist" -> BrandPurpleStart
                            "hospital" -> HighRiskRed
                            else -> ClinicalCyan
                        }
                        if (isSelected) {
                            drawCircle(
                                color = pinColor.copy(alpha = 0.25f),
                                radius = 18.dp.toPx(),
                                center = Offset(px, py)
                            )
                        }
                        drawCircle(
                            color = Color.White,
                            radius = if (isSelected) 10.dp.toPx() else 8.dp.toPx(),
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = pinColor,
                            radius = if (isSelected) 8.dp.toPx() else 6.dp.toPx(),
                            center = Offset(px, py)
                        )
                    }

                    // User Pin ("You are here")
                    drawCircle(
                        color = ClinicalBlue.copy(alpha = 0.25f),
                        radius = 18.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 9.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = ClinicalBlue,
                        radius = 6.5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                // Map Legend badge top-left
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LegendDot(color = ClinicalBlue, label = "You")
                        LegendDot(color = BrandPurpleStart, label = "Neurologist")
                        LegendDot(color = HighRiskRed, label = "Hospital")
                        LegendDot(color = ClinicalCyan, label = "Clinic")
                    }
                }

                // Floating Recenter button top-right
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = {
                            if (hasLocationPermission) {
                                fetchDeviceGpsLocation(context, onLocationUpdated)
                            } else {
                                onLocationUpdated(userLat, userLon, locationLabel)
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("recenter_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Recenter Map",
                            tint = BrandPurpleStart,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Selected Pin Callout overlay at bottom of map
                selectedSpecialist?.let { selected ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(10.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.96f),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${selected.name} (${selected.distance_km} km)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${selected.type} • ${selected.address}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Slate500
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { openGoogleMapsDirections(context, selected.lat, selected.lon) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPurpleStart)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Directions,
                                    contentDescription = "Get Directions",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Directions", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Locating nearby neurologists within 30 km...", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                // Scrollable Specialist Cards list synced with map pins
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    specialists.take(5).forEachIndexed { index, place ->
                        val isSelected = selectedSpecialist?.name == place.name
                        val badgeBg = when (place.type.lowercase()) {
                            "neurologist" -> Color(0xFFF3E8FF)
                            "hospital" -> Color(0xFFFEE2E2)
                            else -> Color(0xFFCFFAFE)
                        }
                        val badgeTextCol = when (place.type.lowercase()) {
                            "neurologist" -> BrandPurpleStart
                            "hospital" -> Color(0xFFB91C1C)
                            else -> Color(0xFF0E7490)
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSpecialist(place) }
                                .testTag("specialist_card_$index"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) Color(0xFFFAF5FF) else Slate100,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) BrandPurpleEnd else Slate200
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = badgeBg
                                        ) {
                                            Text(
                                                text = place.type,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = badgeTextCol,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${place.distance_km} km away",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = HealthyText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = place.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Slate900
                                    )
                                    Text(
                                        text = place.address,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Slate500,
                                        fontSize = 12.5.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                OutlinedButton(
                                    onClick = { openGoogleMapsDirections(context, place.lat, place.lon) },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BrandPurpleStart),
                                    modifier = Modifier.testTag("get_directions_btn_$index")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Directions,
                                        contentDescription = "Get Directions",
                                        tint = BrandPurpleStart,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Directions",
                                        color = BrandPurpleStart,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // View All on Google Maps button
            OutlinedButton(
                onClick = { openAllSpecialistsSearch(context, userLat, userLon) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("view_all_google_maps_btn"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, ClinicalBlue)
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = ClinicalBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View All Neurologists on Google Maps",
                    color = ClinicalBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.5.sp,
            color = Slate700
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchDeviceGpsLocation(
    context: Context,
    onLocationUpdated: (Double, Double, String) -> Unit
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    onLocationUpdated(loc.latitude, loc.longitude, "Live Device GPS")
                } else {
                    onLocationUpdated(19.9975, 73.7898, "Nashik Medical Hub")
                }
            }
            .addOnFailureListener {
                onLocationUpdated(19.9975, 73.7898, "Nashik Medical Hub")
            }
    } catch (e: Exception) {
        onLocationUpdated(19.9975, 73.7898, "Nashik Medical Hub")
    }
}

private fun openGoogleMapsDirections(context: Context, lat: Double, lon: Double) {
    val url = "https://www.google.com/maps/dir/?api=1&destination=$lat,$lon"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}

private fun openAllSpecialistsSearch(context: Context, lat: Double, lon: Double) {
    val url = "https://www.google.com/maps/search/neurologist+movement+disorder+specialist/@$lat,$lon,13z"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    context.startActivity(intent)
}
