package com.learning.syncsense.screens.insightscreen

import SyncSenseBottomBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.learning.syncsense.R
import com.learning.syncsense.screens.SyncSenseTopBar

@Composable
fun InsightsScreen(navController: NavController,) {

    val scrollState = rememberScrollState()

    Box( modifier = Modifier
        .fillMaxSize()
        .paint(
            painter = painterResource(id = R.drawable.ellipse_453),
            contentScale = ContentScale.FillBounds
        )){
        Scaffold(
            bottomBar = { SyncSenseBottomBar(navController,2) },
            containerColor = Color(0x03E99597)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                SyncSenseTopBar("Insights")
                Text("Stability Summary", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                StabilitySummaryCard()
                Text("Cycle Trends", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                CycleTrendsCard()
                Text("Lifestyle Impact", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                LifestyleImpactCard()

                Text("Body & Metabolic Trends", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                BodyMetallicCard()
                Text("Body Signals", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                BodySignalsCard()

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
