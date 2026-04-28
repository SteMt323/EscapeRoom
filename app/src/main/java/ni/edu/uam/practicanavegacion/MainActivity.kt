package ni.edu.uam.practicanavegacion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ni.edu.uam.practicanavegacion.ui.theme.BlueBlock
import ni.edu.uam.practicanavegacion.ui.theme.GreenBlock
import ni.edu.uam.practicanavegacion.ui.theme.OrangeBlock
import ni.edu.uam.practicanavegacion.ui.theme.PracticaNavegacionTheme
import ni.edu.uam.practicanavegacion.ui.theme.RedBlock
import ni.edu.uam.practicanavegacion.ui.theme.YellowBlock

private const val SECRET_CODE = 7

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticaNavegacionTheme {
                EscapeRoomApp()
            }
        }
    }
}

private enum class EscapeScreen(val route: String) {
    Start("inicio"),
    Info("detalle"),
    Profile("perfil")
}

private enum class EscapeResult {
    Pending,
    Success,
    Failure
}

@Composable
fun EscapeRoomApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var firstClueFound by rememberSaveable { mutableStateOf(false) }
    var secondClueFound by rememberSaveable { mutableStateOf(false) }
    var failedAttempts by rememberSaveable { mutableIntStateOf(0) }
    var victories by rememberSaveable { mutableIntStateOf(0) }
    var gamesPlayed by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = EscapeScreen.Start.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(EscapeScreen.Start.route) {
                StartScreen(
                    firstClueFound = firstClueFound,
                    failedAttempts = failedAttempts,
                    victories = victories,
                    onInspectDoor = { firstClueFound = true },
                    onGoToInfo = {
                        navController.navigateSingleTop(EscapeScreen.Info.route)
                    }
                )
            }
            composable(EscapeScreen.Info.route) {
                InfoScreen(
                    secondClueFound = secondClueFound,
                    onToggleClue = { secondClueFound = it },
                    onGoToProfile = {
                        navController.navigateSingleTop(EscapeScreen.Profile.route)
                    },
                    onBack = navController::navigateUp
                )
            }
            composable(EscapeScreen.Profile.route) {
                ProfileScreen(
                    firstClueFound = firstClueFound,
                    secondClueFound = secondClueFound,
                    failedAttempts = failedAttempts,
                    victories = victories,
                    gamesPlayed = gamesPlayed,
                    onRegisterFailure = {
                        failedAttempts += 1
                        gamesPlayed += 1
                    },
                    onRegisterVictory = {
                        victories += 1
                        gamesPlayed += 1
                    },
                    onRestartGame = {
                        firstClueFound = false
                        secondClueFound = false
                        navController.restartAtStart()
                    },
                    onBack = navController::navigateUp
                )
            }
        }
    }
}

@Composable
private fun StartScreen(
    firstClueFound: Boolean,
    failedAttempts: Int,
    victories: Int,
    onInspectDoor: () -> Unit,
    onGoToInfo: () -> Unit
) {
    TetrisScreen(
        roomNumber = "01",
        label = "INICIO",
        title = "Puerta Sellada",
        subtitle = "Entrada al escape room. Puedes tomar la pista o avanzar bajo tu propio riesgo."
    ) {
        ScoreStrip(
            items = listOf(
                "Fallos" to failedAttempts.toString(),
                "Victorias" to victories.toString(),
                "Pista 1" to if (firstClueFound) "ON" else "OFF"
            )
        )

        GamePanel(
            title = "Bloque de entrada",
            body = if (firstClueFound) {
                "Pista opcional tomada: la clave esta entre el 5 y el 9."
            } else {
                "La puerta tiene un patron de bloques. Puedes inspeccionarla para obtener una pista, pero no es obligatorio."
            }
        )

        AnimatedVisibility(
            visible = firstClueFound,
            enter = fadeIn(tween(350)) + slideInVertically { it / 4 },
            exit = fadeOut(tween(250))
        ) {
            HintPanel(text = "Pista 1: el codigo final pertenece a la zona alta del tablero.")
        }

        SecondaryActionButton(
            text = if (firstClueFound) "Pista tomada" else "Inspeccionar puerta",
            enabled = !firstClueFound,
            onClick = onInspectDoor
        )
        PrimaryActionButton(
            text = "Avanzar a informacion",
            onClick = onGoToInfo
        )
    }
}

@Composable
private fun InfoScreen(
    secondClueFound: Boolean,
    onToggleClue: (Boolean) -> Unit,
    onGoToProfile: () -> Unit,
    onBack: () -> Unit
) {
    TetrisScreen(
        roomNumber = "02",
        label = "DETALLE",
        title = "Sala de Pistas",
        subtitle = "Informacion oculta para resolver el reto. La pista ayuda, pero no bloquea el avance."
    ) {
        GamePanel(
            title = "Interruptor de datos",
            body = "Activa la casilla si quieres revelar la pista clave. Si prefieres jugar a ciegas, puedes continuar."
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(2.dp, GreenBlock, RoundedCornerShape(10.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Checkbox(
                checked = secondClueFound,
                onCheckedChange = onToggleClue
            )
            Text(
                text = "Revelar informacion oculta",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        AnimatedVisibility(
            visible = secondClueFound,
            enter = fadeIn(tween(350)) + slideInVertically { it / 4 },
            exit = fadeOut(tween(250))
        ) {
            HintPanel(text = "Pista 2: el codigo correcto es $SECRET_CODE.")
        }

        PrimaryActionButton(
            text = "Avanzar a perfil",
            onClick = onGoToProfile
        )
        SecondaryActionButton(text = "Volver al inicio", onClick = onBack)
    }
}

@Composable
private fun ProfileScreen(
    firstClueFound: Boolean,
    secondClueFound: Boolean,
    failedAttempts: Int,
    victories: Int,
    gamesPlayed: Int,
    onRegisterFailure: () -> Unit,
    onRegisterVictory: () -> Unit,
    onRestartGame: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCode by rememberSaveable { mutableIntStateOf(5) }
    var result by rememberSaveable { mutableStateOf(EscapeResult.Pending.name) }
    val escapeResult = EscapeResult.valueOf(result)
    val cluesFound = listOf(firstClueFound, secondClueFound).count { it }

    TetrisScreen(
        roomNumber = "03",
        label = "PERFIL",
        title = "Perfil de Escape",
        subtitle = "Introduce el codigo final y el resumen se actualizara con tu resultado."
    ) {
        ScoreStrip(
            items = listOf(
                "Partidas" to gamesPlayed.toString(),
                "Victorias" to victories.toString(),
                "Fallos" to failedAttempts.toString()
            )
        )

        GamePanel(
            title = "Resumen de partida",
            body = "Pistas tomadas: $cluesFound de 2\n" +
                "Estado actual: ${escapeResult.readableName()}\n" +
                "Codigo seleccionado: $selectedCode"
        )

        CodePanel(
            selectedCode = selectedCode,
            enabled = escapeResult == EscapeResult.Pending,
            onCodeChange = { selectedCode = it },
            secondClueFound = secondClueFound
        )

        Crossfade(
            targetState = escapeResult,
            animationSpec = tween(350),
            label = "profile-result"
        ) { currentResult ->
            when (currentResult) {
                EscapeResult.Pending -> HintPanel(
                    text = "Aun no hay resultado. Prueba el codigo para actualizar tu perfil de juego."
                )

                EscapeResult.Success -> HintPanel(
                    text = "Victoria registrada. Tu perfil suma una nueva salida exitosa."
                )

                EscapeResult.Failure -> HintPanel(
                    text = "Fallo registrado. El resumen ya actualizo tus intentos fallidos."
                )
            }
        }

        PrimaryActionButton(
            text = if (escapeResult == EscapeResult.Pending) "Probar codigo" else "Reiniciar juego",
            onClick = {
                if (escapeResult != EscapeResult.Pending) {
                    onRestartGame()
                } else if (selectedCode == SECRET_CODE) {
                    onRegisterVictory()
                    result = EscapeResult.Success.name
                } else {
                    onRegisterFailure()
                    result = EscapeResult.Failure.name
                }
            }
        )

        if (escapeResult == EscapeResult.Pending) {
            SecondaryActionButton(text = "Volver a pistas", onClick = onBack)
        }
    }
}

private fun EscapeResult.readableName(): String {
    return when (this) {
        EscapeResult.Pending -> "En progreso"
        EscapeResult.Success -> "Victoria"
        EscapeResult.Failure -> "Derrota"
    }
}

@Composable
private fun TetrisScreen(
    roomNumber: String,
    label: String,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        Color(0xFF0B1020)
                    )
                )
            )
    ) {
        TetrisBackgroundBlocks()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            TetrisHeader(roomNumber = roomNumber, label = label)
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = YellowBlock
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
            )
            Spacer(modifier = Modifier.height(22.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun TetrisHeader(roomNumber: String, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Tetromino(
                colors = listOf(RedBlock, YellowBlock, GreenBlock, BlueBlock),
                modifier = Modifier.size(42.dp)
            )
            Text(
                text = "ROOM $roomNumber",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun TetrisBackgroundBlocks() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 22.dp, start = 12.dp, end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniBlock(color = BlueBlock.copy(alpha = 0.18f))
            MiniBlock(color = GreenBlock.copy(alpha = 0.18f))
            MiniBlock(color = YellowBlock.copy(alpha = 0.18f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Tetromino(
                colors = listOf(
                    RedBlock.copy(alpha = 0.14f),
                    RedBlock.copy(alpha = 0.14f),
                    OrangeBlock.copy(alpha = 0.14f),
                    OrangeBlock.copy(alpha = 0.14f)
                ),
                modifier = Modifier.size(58.dp)
            )
        }
    }
}

@Composable
private fun Tetromino(
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            MiniBlock(color = colors[0], modifier = Modifier.weight(1f))
            MiniBlock(color = colors[1], modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            MiniBlock(color = colors[2], modifier = Modifier.weight(1f))
            MiniBlock(color = colors[3], modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MiniBlock(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(16.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(color)
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(3.dp))
    )
}

@Composable
private fun ScoreStrip(items: List<Pair<String, String>>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEachIndexed { index, item ->
            val color = listOf(BlueBlock, GreenBlock, RedBlock, OrangeBlock)[index % 4]
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.22f))
                    .border(2.dp, color, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = item.second,
                    style = MaterialTheme.typography.titleMedium,
                    color = color,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.first,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun GamePanel(
    title: String,
    body: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun HintPanel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(YellowBlock.copy(alpha = 0.18f))
            .border(2.dp, YellowBlock, RoundedCornerShape(10.dp))
            .padding(16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CodePanel(
    selectedCode: Int,
    enabled: Boolean,
    secondClueFound: Boolean,
    onCodeChange: (Int) -> Unit
) {
    GamePanel(
        title = if (secondClueFound) "Panel con pista" else "Panel sin pista",
        body = if (secondClueFound) {
            "La pista indica probar con el numero $SECRET_CODE. Ajusta el bloque-codigo con el slider."
        } else {
            "No tomaste la pista final. Aun puedes probar cualquier codigo del 0 al 10."
        }
    )
    Text(
        text = selectedCode.toString().padStart(2, '0'),
        style = MaterialTheme.typography.headlineLarge,
        color = YellowBlock,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BlueBlock.copy(alpha = 0.22f))
            .border(2.dp, BlueBlock, RoundedCornerShape(10.dp))
            .padding(14.dp)
    )
    Slider(
        value = selectedCode.toFloat(),
        onValueChange = { onCodeChange(it.toInt()) },
        enabled = enabled,
        valueRange = 0f..10f,
        steps = 9,
        modifier = Modifier.minimumInteractiveComponentSize()
    )
}

@Composable
private fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color(0xFF06111F)
        )
    ) {
        Text(text = text.uppercase(), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecondaryActionButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary)
    ) {
        Text(text = text.uppercase(), fontWeight = FontWeight.Bold)
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

private fun NavHostController.restartAtStart() {
    navigate(EscapeScreen.Start.route) {
        popUpTo(EscapeScreen.Start.route) {
            inclusive = true
        }
        launchSingleTop = true
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    PracticaNavegacionTheme {
        StartScreen(
            firstClueFound = true,
            failedAttempts = 1,
            victories = 2,
            onInspectDoor = {},
            onGoToInfo = {}
        )
    }
}
