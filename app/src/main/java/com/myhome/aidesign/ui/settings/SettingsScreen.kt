package com.myhome.aidesign.ui.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myhome.aidesign.R
import com.myhome.aidesign.config.AppConfig
import com.myhome.aidesign.ui.theme.*

@Composable
fun SettingsScreen(
    onOpenLanguage: () -> Unit,
    onOpenLegalDoc: (docType: String) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(6.dp))

        SettingsItemCard(
            icon = Icons.Rounded.Language,
            title = stringResource(R.string.change_language),
            onClick = onOpenLanguage
        )
        SettingsItemCard(
            icon = Icons.Rounded.Security,
            title = stringResource(R.string.privacy_policy),
            onClick = { onOpenLegalDoc("privacy") }
        )
        SettingsItemCard(
            icon = Icons.Rounded.Description,
            title = stringResource(R.string.terms_conditions),
            onClick = { onOpenLegalDoc("terms") }
        )
        SettingsItemCard(
            icon = Icons.Rounded.Info,
            title = stringResource(R.string.about_app),
            onClick = { onOpenLegalDoc("about") }
        )
        SettingsItemCard(
            icon = Icons.Rounded.Share,
            title = stringResource(R.string.share_app),
            onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Check out My Home AI Design - Transform your home and rooms with AI! https://play.google.com/store/apps/details?id=${AppConfig.playStoreId}"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share My Home AI Design"))
            }
        )
        SettingsItemCard(
            icon = Icons.Rounded.StarRate,
            title = stringResource(R.string.rate_us),
            onClick = {
                val uri = Uri.parse("market://details?id=${AppConfig.playStoreId}")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                runCatching { context.startActivity(intent) }.onFailure {
                    Toast.makeText(context, "Store listing will open once published on Google Play.", Toast.LENGTH_SHORT).show()
                }
            }
        )
        SettingsItemCard(
            icon = Icons.Rounded.Email,
            title = stringResource(R.string.contact_us),
            onClick = {
                val email = AppConfig.contactEmail.ifBlank { "muheb.playstore@gmail.com" }
                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$email")
                    putExtra(Intent.EXTRA_SUBJECT, "My Home AI Design Support")
                }
                runCatching { context.startActivity(mailIntent) }.onFailure {
                    Toast.makeText(context, "Email: $email", Toast.LENGTH_LONG).show()
                }
            }
        )
    }
}

@Composable
private fun SettingsItemCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardCream),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = AntiqueGold)
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                color = CharcoalBlack,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = WarmGray)
        }
    }
}

@Composable
fun LegalDocumentScreen(
    docType: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val title = when (docType) {
        "privacy" -> stringResource(R.string.privacy_policy)
        "terms" -> stringResource(R.string.terms_conditions)
        else -> stringResource(R.string.about_app)
    }

    val webUrl = when (docType) {
        "privacy" -> AppConfig.privacyPolicyUrl
        "terms" -> AppConfig.termsUrl
        else -> ""
    }

    val body = when (docType) {
        "privacy" -> """
            PRIVACY POLICY FOR MY HOME AI DESIGN

            Effective Date: December 17, 2026
            Developer / Owner: Shafi Ur Rehman
            Contact Email: muheb.playstore@gmail.com

            1. No Account Required:
            My Home AI Design does not require registration, email, or passwords.

            2. Photo Picker & Camera Access:
            The App accesses only the specific photo you select via Android Photo Picker or capture via Camera when you tap "Take a Photo".

            3. Ephemeral AI Processing:
            When you tap "Generate with AI", your selected photo and design options are sent securely over HTTPS to our serverless AI gateway (Cloudflare Workers AI) solely to return your redesigned image. Photos are not permanently stored on our servers.

            4. Saving to Gallery & Local Settings:
            Generated designs are saved to Pictures/MyHomeAIDesign/ only when you explicitly tap "Save to Gallery". Language preferences are stored locally on your device.

            5. Free Access & Future Paid Packages:
            The App is currently free to use. Any future optional paid packages or subscriptions will be handled securely via Google Play Billing.
        """.trimIndent()
        "terms" -> """
            TERMS AND CONDITIONS FOR MY HOME AI DESIGN

            Effective Date: December 17, 2026
            Developer / Owner: Shafi Ur Rehman
            Contact Email: muheb.playstore@gmail.com

            1. Conceptual AI Visualizations:
            All AI-generated room, home, flooring, and wall designs are conceptual visualizations for inspiration only. Always consult licensed architects or contractors before renovation or construction.

            2. Free Access & Future Paid Packages:
            The App is currently free (subject to fair-use daily limits). Optional paid packages or subscriptions may be introduced in future updates via Google Play Billing.

            3. User Content:
            You retain ownership of your photos and must only upload content you have the right to use.

            4. Intellectual Property:
            App branding, interface, and code belong to Shafi Ur Rehman.
        """.trimIndent()
        else -> """
            My Home AI Design (v1.0.0)
            Developer: Shafi Ur Rehman
            Support: muheb.playstore@gmail.com

            Transform Your Space with AI.
            Redesign your Rooms, Home Exterior, Flooring, and Walls in seconds using AI—and save or share your favorite results directly to your phone gallery.
        """.trimIndent()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .systemBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CharcoalBlack)
            }
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = CardCream),
            border = BorderStroke(1.dp, SoftBorder)
        ) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            )
        }

        if (webUrl.isNotBlank()) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl))
                    runCatching { context.startActivity(intent) }.onFailure {
                        Toast.makeText(context, "Unable to open browser.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold)
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Open Official Webpage", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}