package com.example.twes



import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.drawable.toDrawable
import coil.compose.AsyncImage
import java.io.File
import java.io.FileOutputStream

// Data Classes
data class CardTemplate(
    val id: Int,
    val name: String,
    val gradientColors: List<Color>,
    val decoration: String
)

data class GreetingCard(
    val title: String = "",
    val recipient: String = "",
    val message: String = "",
    val sender: String = "",
    val template: CardTemplate
)

// Sample Templates
val sampleTemplates = listOf(
    CardTemplate(1, "عيد ميلاد", listOf(Color(0xFFF093FB), Color(0xFFF5576C)), "🎂"),
    CardTemplate(2, "زواج", listOf(Color(0xFF4FACFE), Color(0xFF00F2FE)), "💍"),
    CardTemplate(3, "تخرج", listOf(Color(0xFF43E97B), Color(0xFF38F9D7)), "🎓"),
    CardTemplate(4, "نجاح", listOf(Color(0xFFFA709A), Color(0xFFFEE140)), "🌟"),
    CardTemplate(5, "تهاني", listOf(Color(0xFFA8EDEA), Color(0xFFFED6E3)), "🎉"),
    CardTemplate(6, "مناسبة", listOf(Color(0xFFFF9A9E), Color(0xFFFECFEF)), "🎊")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GreetingCardMakerApp()
        }
    }
}

@Composable
fun GreetingCardMakerApp() {
    var selectedTemplate by remember { mutableStateOf(sampleTemplates[0]) }
    var cardTitle by remember { mutableStateOf("بطاقة تهنئة") }
    var recipientName by remember { mutableStateOf("") }
    var cardMessage by remember { mutableStateOf("") }
    var senderName by remember { mutableStateOf("") }
    var savedCards by remember { mutableStateOf<List<GreetingCard>>(emptyList()) }
    var showSaveDialog by remember { mutableStateOf(false) }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF667EEA)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title
                Text(
                    text = "صانع البطاقات والتهاني",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 20.dp)
                )

                // Templates Horizontal Scroll
                CardTemplateSelector(
                    templates = sampleTemplates,
                    selectedTemplate = selectedTemplate,
                    onTemplateSelected = { selectedTemplate = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input Fields
                CardInputFields(
                    cardTitle = cardTitle,
                    recipientName = recipientName,
                    cardMessage = cardMessage,
                    senderName = senderName,
                    onCardTitleChange = { cardTitle = it },
                    onRecipientNameChange = { recipientName = it },
                    onCardMessageChange = { cardMessage = it },
                    onSenderNameChange = { senderName = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Card Preview
                CardPreview(
                    title = cardTitle,
                    recipient = recipientName,
                    message = cardMessage,
                    sender = senderName,
                    template = selectedTemplate
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showSaveDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Text("حفظ")
                    }

                    Button(
                        onClick = { /* Export logic */ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        )
                    ) {
                        Text("تصدير صورة")
                    }
                }

                // Saved Cards Section
                if (savedCards.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "البطاقات المحفوظة",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    savedCards.forEach { card ->
                        SavedCardItem(card = card)
                    }
                }
            }
        }
    }
}

@Composable
fun CardTemplateSelector(
    templates: List<CardTemplate>,
    selectedTemplate: CardTemplate,
    onTemplateSelected: (CardTemplate) -> Unit
) {
    Column {
        Text(
            text = "اختر التصميم",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(templates) { template ->
                TemplateCard(
                    template = template,
                    isSelected = template.id == selectedTemplate.id,
                    onClick = { onTemplateSelected(template) }
                )
            }
        }
    }
}

@Composable
fun TemplateCard(
    template: CardTemplate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(140.dp)
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 4.dp else 0.dp,
                color = if (isSelected) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .background(
                brush = Brush.linearGradient(
                    colors = template.gradientColors
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = template.decoration,
                fontSize = 40.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = template.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun CardInputFields(
    cardTitle: String,
    recipientName: String,
    cardMessage: String,
    senderName: String,
    onCardTitleChange: (String) -> Unit,
    onRecipientNameChange: (String) -> Unit,
    onCardMessageChange: (String) -> Unit,
    onSenderNameChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CustomTextField(
                label = "عنوان البطاقة",
                value = cardTitle,
                onValueChange = onCardTitleChange
            )

            CustomTextField(
                label = "إلى (اسم المستلم)",
                value = recipientName,
                onValueChange = onRecipientNameChange
            )

            CustomTextField(
                label = "الرسالة",
                value = cardMessage,
                onValueChange = onCardMessageChange,
                maxLines = 4
            )

            CustomTextField(
                label = "من (المرسل)",
                value = senderName,
                onValueChange = onSenderNameChange
            )
        }
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    maxLines: Int = 1
) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(4.dp))
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5)
            ),
            maxLines = maxLines
        )
    }
}

@Composable
fun CardPreview(
    title: String,
    recipient: String,
    message: String,
    sender: String,
    template: CardTemplate
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(350.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = template.gradientColors
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = template.decoration,
                    fontSize = 50.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (recipient.isNotEmpty()) {
                    Text(
                        text = "إلى: $recipient",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (sender.isNotEmpty()) {
                    Text(
                        text = "من: $sender",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SavedCardItem(card: GreetingCard) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.9f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = card.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = "إلى: ${card.recipient}",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}