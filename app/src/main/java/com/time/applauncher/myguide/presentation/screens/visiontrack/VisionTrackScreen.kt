package com.time.applauncher.myguide.presentation.screens.visiontrack

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Palette ────────────────────────────────────────────────────────────────
private val BgDark = Color(0xFF130D22)
private val BgCard = Color(0xFF1C1535)
private val PurplePrimary = Color(0xFF7C3AED)
private val PurpleLight = Color(0xFF9F67F8)
private val PurpleDim = Color(0xFF3D2A60)
private val CyanAccent = Color(0xFF22D3EE)
private val AmberAccent = Color(0xFFF59E0B)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFF9CA3AF)
private val TextDim = Color(0xFF55506A)
private val NavBg = Color(0xFF0D0A1E)

// ── Screen ─────────────────────────────────────────────────────────────────
@Composable
fun VisionTrackScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 88.dp)
        ) {
            TopBar()
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "What is your next vision?",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                )
                Spacer(Modifier.height(16.dp))
                VisionInputCard()
                Spacer(Modifier.height(28.dp))
                RoadmapSection()
                Spacer(Modifier.height(28.dp))
                TodoSection()
                Spacer(Modifier.height(8.dp))
            }
        }
        BottomNavBar(modifier = Modifier.align(Alignment.BottomCenter))
    }
}

// ── Top Bar ─────────────────────────────────────────────────────────────────
@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(PurplePrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Settings,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            "VisionTrack AI",
            color = TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.Filled.Notifications,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .size(38.dp)
                .border(2.dp, PurplePrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ── Vision Input Card ───────────────────────────────────────────────────────
@Composable
private fun VisionInputCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
        ) {
            Text(
                "I want to learn conversational\nFrench in 3 months...",
                color = TextDim,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF5B21B6), Color(0xFF7C3AED))
                    ),
                    shape = RoundedCornerShape(50.dp)
                )
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text("✦", color = TextPrimary, fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Generate AI Roadmap",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

// ── Roadmap Section ──────────────────────────────────────────────────────────
@Composable
private fun RoadmapSection() {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.AltRoute,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Roadmap",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .border(1.dp, PurpleLight, RoundedCornerShape(50.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text("Active", color = PurpleLight, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(20.dp))
        RoadmapTimeline()
    }
}

@Composable
private fun RoadmapTimeline() {
    Row(modifier = Modifier.fillMaxWidth()) {
        // Left: circles + connecting lines
        Column(
            modifier = Modifier.width(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            // Phase 1 – completed
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(PurplePrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(
                        Brush.verticalGradient(listOf(PurplePrimary, PurpleDim))
                    )
            )
            // Phase 2 – active
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(2.dp, PurplePrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(PurplePrimary, CircleShape)
                )
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(Color(0xFF2A2040))
            )
            // Phase 3 – locked
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .border(2.dp, Color(0xFF3D3054), CircleShape)
            )
            Spacer(Modifier.height(14.dp))
        }

        Spacer(Modifier.width(14.dp))

        // Right: phase cards
        Column(modifier = Modifier.weight(1f)) {
            Phase1Card()
            Spacer(Modifier.height(12.dp))
            Phase2Card()
            Spacer(Modifier.height(12.dp))
            Phase3Card()
        }
    }
}

@Composable
private fun Phase1Card() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            "Phase 1: Basics",
            color = PurpleLight,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Grammar fundamentals and essential vocabulary (500 words).",
            color = TextSecondary,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "COMPLETED 100%",
            color = TextDim,
            fontSize = 11.sp,
            letterSpacing = 0.6.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun Phase2Card() {
    // Gradient border wrapper
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(PurplePrimary, CyanAccent)),
                shape = RoundedCornerShape(13.dp)
            )
            .padding(1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1330), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Text(
                "Phase 2: Conversational",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Daily scenario practice and listening comprehension.",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(14.dp))
            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color(0xFF2A2040), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.28f)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(listOf(PurplePrimary, PurpleLight)),
                            RoundedCornerShape(3.dp)
                        )
                )
            }
        }
    }
}

@Composable
private fun Phase3Card() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            "Phase 3: Fluent",
            color = TextDim,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Nuanced expressions and fast-paced interaction.",
            color = TextDim,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

// ── To-Do Section ────────────────────────────────────────────────────────────
@Composable
private fun TodoSection() {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.Checklist,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "To-Do List",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(16.dp))
        CompletedTodoItem("Review verb conjugation")
        Spacer(Modifier.height(10.dp))
        PendingTodoItem("Complete 15-min audio drill")
        Spacer(Modifier.height(10.dp))
        WeeklyVerificationCard()
    }
}

@Composable
private fun CompletedTodoItem(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(PurplePrimary)
        )
        Spacer(Modifier.width(14.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(PurplePrimary, RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            color = TextDim,
            fontSize = 15.sp,
            textDecoration = TextDecoration.LineThrough,
            modifier = Modifier.padding(vertical = 18.dp)
        )
    }
}

@Composable
private fun PendingTodoItem(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(CyanAccent)
        )
        Spacer(Modifier.width(14.dp))
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(1.5.dp, TextSecondary, RoundedCornerShape(5.dp))
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            color = TextPrimary,
            fontSize = 15.sp,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 18.dp)
        )
        Icon(
            Icons.Filled.Schedule,
            contentDescription = null,
            tint = TextDim,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(16.dp))
    }
}

@Composable
private fun WeeklyVerificationCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard)
    ) {
        // Amber left bar
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(AmberAccent)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            // Card title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFF2A1E0A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Security,
                        contentDescription = null,
                        tint = AmberAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Weekly AI Verification",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(14.dp))
            // Proof of work row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Shield,
                    contentDescription = null,
                    tint = AmberAccent,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "PROOF OF WORK REQUIRED",
                    color = AmberAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFF2A1E0A), RoundedCornerShape(4.dp))
                        .border(1.dp, AmberAccent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "PENDING",
                        color = AmberAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Upload a 30-second recording of your conversational practice to unlock next milestones.",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(14.dp))
            // Submit Evidence button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A1400), RoundedCornerShape(8.dp))
                    .border(1.5.dp, AmberAccent, RoundedCornerShape(8.dp))
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Submit Evidence",
                    color = AmberAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ── Bottom Nav Bar ────────────────────────────────────────────────────────────
@Composable
private fun BottomNavBar(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(NavBg)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(Icons.Filled.AltRoute, "ROADMAP", isActive = true, Modifier.weight(1f))
            NavItem(Icons.Filled.BarChart, "STATS", isActive = false, Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
            NavItem(Icons.Filled.Groups, "COMMUNITY", isActive = false, Modifier.weight(1f))
            NavItem(Icons.Filled.Settings, "SETTINGS", isActive = false, Modifier.weight(1f))
        }
        // FAB
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-22).dp)
                .size(56.dp)
                .background(PurplePrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = if (isActive) PurplePrimary else TextDim
    Column(
        modifier = modifier.padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = tint,
            fontSize = 9.sp,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            letterSpacing = 0.3.sp
        )
    }
}
