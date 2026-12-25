package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.College
import com.example.ui.components.BrandWordmark
import com.example.ui.components.CampusDrawableImage
import com.example.ui.theme.HiveInk
import com.example.ui.theme.HoneyBright
import com.example.ui.theme.HoneyHero
import com.example.ui.theme.HoneySoft

@Composable
fun WelcomeScreen(
    onEnterDemo: () -> Unit,
    onSignInEmail: (String) -> Unit,
    onOpenRegistration: () -> Unit,
    onOpenCollegeRequest: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var showEmailForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BrandWordmark()

        Surface(
            color = HoneyHero,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                CampusDrawableImage(
                    drawableRes = R.drawable.img_bee_hero,
                    contentDescription = "CamBuzz mascot",
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Your private campus hive.",
                    style = MaterialTheme.typography.displayLarge,
                    color = HiveInk
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "College feed, event calendar with QR passes, clubs, student marketplace, direct messages, and your academic desk.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = HiveInk.copy(alpha = 0.85f)
                )
            }
        }

        if (showEmailForm) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sign in with college email", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSignInEmail(email) },
                        colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Continue") }
                }
            }
        }

        Button(
            onClick = onEnterDemo,
            colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("enter_demo_button")
        ) {
            Text("Enter Riverdale College", style = MaterialTheme.typography.titleMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { showEmailForm = !showEmailForm },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Sign in") }
            OutlinedButton(
                onClick = onOpenRegistration,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Apply with ID") }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(16.dp),
                onClick = onOpenCollegeRequest
            ) {
                Text(
                    "Can’t find your college? Request it",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            FeatureMini(Icons.Outlined.CalendarToday, "Events")
            FeatureMini(Icons.Outlined.Group, "Clubs")
            FeatureMini(Icons.Outlined.Storefront, "Market")
            FeatureMini(Icons.Outlined.Shield, "Verified")
        }
    }
}

@Composable
private fun FeatureMini(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(color = HoneySoft, shape = RoundedCornerShape(12.dp)) {
            Icon(icon, contentDescription = null, tint = HiveInk, modifier = Modifier.padding(10.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun RegistrationScreen(
    colleges: List<College>,
    onBack: () -> Unit,
    onSubmit: (college: String, name: String, username: String, roll: String, dept: String, year: Int, sem: Int, invite: String) -> Unit,
    onRequestCollege: () -> Unit
) {
    var selectedCollege by remember { mutableStateOf(colleges.firstOrNull()?.name ?: "Riverdale College") }
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var roll by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var year by remember { mutableIntStateOf(1) }
    var sem by remember { mutableIntStateOf(1) }
    var invite by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Join your college", style = MaterialTheme.typography.headlineMedium)
        }

        Surface(color = HoneyBright, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Student verification", style = MaterialTheme.typography.labelLarge, color = HiveInk)
                Text(
                    "Only your college administrators review your application. Roll number stays private after approval.",
                    style = MaterialTheme.typography.bodySmall,
                    color = HiveInk.copy(alpha = 0.8f)
                )
            }
        }

        Text("Select college", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colleges.filter { it.status == "Open" }.forEach { c ->
                FilterChip(
                    selected = selectedCollege == c.name,
                    onClick = { selectedCollege = c.name },
                    label = { Text(c.name) }
                )
            }
        }
        Surface(color = Color.Transparent, onClick = onRequestCollege) {
            Text(
                "Can’t find it? Request a college →",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full name (as on ID)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username (e.g. anu_24)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Year:", style = MaterialTheme.typography.labelMedium)
            (1..4).forEach { y ->
                FilterChip(selected = year == y, onClick = { year = y; sem = (y * 2) - 1 }, label = { Text("$y") })
            }
        }
        OutlinedTextField(value = invite, onValueChange = { invite = it }, label = { Text("Invite code (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

        Button(
            onClick = {
                if (fullName.isBlank() || username.isBlank() || roll.isBlank() || dept.isBlank()) {
                    error = "Please fill all required student details."
                    return@Button
                }
                onSubmit(selectedCollege, fullName, username, roll, dept, year, sem, invite)
            },
            colors = ButtonDefaults.buttonColors(containerColor = HiveInk, contentColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Submit for approval")
        }
    }
}
