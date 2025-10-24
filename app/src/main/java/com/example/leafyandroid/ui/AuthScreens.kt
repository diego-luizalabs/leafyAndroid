package com.example.leafyandroid.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.leafyandroid.ui.theme.CorDestaque
import com.example.leafyandroid.ui.theme.CorFolhaClara
import com.example.leafyandroid.ui.theme.CorTerra
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext

// NOTA: A classe Screen está no final do MainActivity.kt para evitar duplicação.

@Composable
fun WelcomeScreenCompose(navController: NavController, viewModel: AppDataStoreViewModel) {

    var animationTriggered by remember { mutableStateOf(false) }

    val leafRotation by animateFloatAsState(
        targetValue = if (animationTriggered) 0f else -180f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 100f), label = "leafRotation"
    )
    val leafOffset by animateFloatAsState(
        targetValue = if (animationTriggered) 0f else -200f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 100f), label = "leafOffset"
    )
    val leafOpacity by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 100f), label = "leafOpacity"
    )

    // Converte dp para pixels para o slideInVertically
    val density = LocalDensity.current.density
    val initialOffset = with(LocalDensity.current) { 200.dp.roundToPx() }

    LaunchedEffect(Unit) {
        animationTriggered = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(modifier = Modifier.height(30.dp))

            // --- Ícone (Leaf) com Animação ---
            Icon(
                imageVector = Icons.Default.Person, // Placeholder para o ícone de folha
                contentDescription = "Leafy Logo",
                tint = CorFolhaClara,
                modifier = Modifier
                    .size(100.dp)
                    .offset(y = leafOffset.dp)
                    .graphicsLayer { rotationZ = leafRotation }
                    .alpha(leafOpacity)
            )

            // --- Textos ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "LEAFY",
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Black,
                    color = CorTerra
                )
                Text(
                    "Sua jornada para um futuro mais verde começa aqui.",
                    fontSize = 20.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(leafOpacity)
                )
            }.padding(.horizontal)

            Spacer(modifier = Modifier.weight(1f))

            // --- Botões ---
            Column(spacing = 20.dp, horizontalAlignment = Alignment.CenterHorizontally) {

                // Botão Estudante
                AnimatedVisibility(
                    visible = animationTriggered,
                    // Animação de subida
                    enter = slideInVertically(initialOffsetY = { initialOffset }) + fadeIn(initialAlpha = 0f)
                ) {
                    LeafyRoleButton(
                        text = "Sou Estudante",
                        icon = Icons.Default.Person,
                        backgroundColor = CorFolhaClara,
                        onClick = { viewModel.setRoleAndNavigate(UserRole.ESTUDANTE, navController) }
                    )
                }

                // Botão Educador
                AnimatedVisibility(
                    visible = animationTriggered,
                    // Animação de subida
                    enter = slideInVertically(initialOffsetY = { initialOffset }) + fadeIn(initialAlpha = 0f)
                ) {
                    LeafyRoleButton(
                        text = "Sou Educador",
                        icon = Icons.Default.Person,
                        backgroundColor = CorDestaque,
                        onClick = { viewModel.setRoleAndNavigate(UserRole.EDUCADOR, navController) }
                    )
                }
            }
                .padding(.horizontal)

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun LeafyRoleButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
// NOTA: As outras telas (Login, Cadastro, Main) serão criadas aqui no AuthScreens.kt posteriormente.