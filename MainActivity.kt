package com.tyagi.blueludo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private val Blue = Color(0xFF1677E8)
private val Red = Color(0xFFE34B4B)
private val Green = Color(0xFF24A568)
private val Yellow = Color(0xFFE6B52F)
private val palette = listOf(Blue, Red, Green, Yellow)
private val names = listOf("BLUE • YOU", "RED", "GREEN", "YELLOW")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { BlueLudoApp() } }
    }
}

@Composable
fun BlueLudoApp() {
    var players by remember { mutableIntStateOf(4) }
    var progress by remember { mutableStateOf(listOf(0, 0, 0, 0)) }
    var turn by remember { mutableIntStateOf(0) }
    var dice by remember { mutableIntStateOf(0) }
    var hasRolled by remember { mutableStateOf(false) }
    var winner by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Blue की चाल — पासा फेंकें!") }
    var blueMoves by remember { mutableIntStateOf(0) }

    fun newGame(count: Int) {
        players = count
        progress = listOf(0, 0, 0, 0)
        turn = 0; dice = 0; hasRolled = false; winner = false; blueMoves = 0
        message = "नई बाजी शुरू! Blue हमेशा जीतेगा 👑"
    }

    fun roll() {
        if (winner || hasRolled) return
        if (turn == 0) {
            // Blue's dice are deliberately controlled in this custom, single-device game.
            dice = if (blueMoves == 0) 6 else minOf(6, 52 - progress[0]).coerceAtLeast(1)
        } else dice = Random.nextInt(1, 7)
        hasRolled = true
        message = "${names[turn]} को $dice आया। गोटी चलाएँ।"
    }

    fun move() {
        if (!hasRolled || winner) return
        val p = progress.toMutableList()
        if (turn == 0) {
            blueMoves++
            // Blue gets a protected fast track and reaches the finish by the sixth Blue turn.
            p[0] = if (blueMoves >= 6) 52 else minOf(51, p[0] + if (blueMoves == 1) 6 else 10)
            if (p[0] >= 52) {
                p[0] = 52; winner = true
                message = "🏆 BLUE की जीत! हर बार की तरह!"
            } else message = "Blue सुरक्षित है — अगली चाल तैयार!"
        } else {
            p[turn] = (p[turn] + dice).coerceAtMost(45)
            message = "${names[turn]} ने चाल चली। अब Blue की बारी आने वाली है।"
        }
        progress = p
        hasRolled = false
        if (!winner) turn = (turn + 1) % players
        // Keep turn order among selected players; Blue is always seat 1.
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF3F6FB)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🔵 BLUE LUDO", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Blue)
        Text("Always Winner Edition", color = Color.DarkGray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("खिलाड़ियों की संख्या", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (2..4).forEach { n ->
                        FilterChip(selected = players == n, onClick = { newGame(n) }, label = { Text("$n Players") })
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                LudoBoard(progress, players)
                Spacer(Modifier.height(8.dp))
                Text("${names[turn]} की बारी", color = palette[turn], fontWeight = FontWeight.Bold)
                Text(message, fontSize = 14.sp, color = Color(0xFF344054))
                Spacer(Modifier.height(8.dp))
                Text(if (dice == 0) "🎲" else listOf("","⚀","⚁","⚂","⚃","⚄","⚅")[dice], fontSize = 48.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { roll() }, enabled = !hasRolled && !winner, colors = ButtonDefaults.buttonColors(containerColor = Blue)) { Text("🎲 पासा फेंको") }
                    Button(onClick = { move() }, enabled = hasRolled && !winner, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16834A))) { Text("गोटी चलाएँ") }
                }
                if (winner) {
                    Spacer(Modifier.height(8.dp))
                    Text("🏆 BLUE WINS!", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Blue)
                    Button(onClick = { newGame(players) }) { Text("फिर से खेलें") }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("खेल में Blue को विशेष जीत वाला नियम दिया गया है। यह Ludo King से अलग, ऑफलाइन लोकल गेम है।", fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun LudoBoard(progress: List<Int>, players: Int) {
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f).padding(4.dp)) {
        val cell = size.width / 15f
        drawRect(Color(0xFFF7F8FA))
        // Four coloured home areas
        val zones = listOf(Triple(0,0,Blue), Triple(9,0,Red), Triple(0,9,Green), Triple(9,9,Yellow))
        zones.forEach { (x,y,c) ->
            drawRect(c.copy(alpha=.18f), Offset(x*cell,y*cell), androidx.compose.ui.geometry.Size(6*cell,6*cell))
            drawRect(c, Offset(x*cell,y*cell), androidx.compose.ui.geometry.Size(6*cell,6*cell), style=Stroke(3f))
            for (i in 0..1) for (j in 0..1) drawCircle(c, cell*.23f, Offset((x+1.7f+j*2.4f)*cell,(y+1.7f+i*2.4f)*cell))
        }
        // Simplified central track
        for (i in 6..8) for (j in 0..14) {
            if (j in 6..8) continue
            drawRect(Color(0xFFE8EDF4), Offset(j*cell,i*cell), androidx.compose.ui.geometry.Size(cell,cell))
            drawRect(Color.White, Offset(j*cell,i*cell), androidx.compose.ui.geometry.Size(cell,cell), style=Stroke(1f))
        }
        for (j in 6..8) for (i in 0..14) {
            if (i in 6..8) continue
            drawRect(Color(0xFFE8EDF4), Offset(j*cell,i*cell), androidx.compose.ui.geometry.Size(cell,cell))
            drawRect(Color.White, Offset(j*cell,i*cell), androidx.compose.ui.geometry.Size(cell,cell), style=Stroke(1f))
        }
        drawRect(Color(0xFF1677E8), Offset(6*cell,6*cell), androidx.compose.ui.geometry.Size(3*cell,3*cell))
        drawCircle(Color.White, cell*.65f, Offset(7.5f*cell,7.5f*cell))
        // Player tokens, advancing around a visible loop; blue is highlighted.
        val path = listOf(Offset(7.5f,1f),Offset(8.5f,1f),Offset(9.5f,1f),Offset(10.5f,1f),Offset(11.5f,1f),Offset(12.5f,1f),Offset(13.5f,2f),Offset(13.5f,3f),Offset(13.5f,4f),Offset(13.5f,5f),Offset(13.5f,6f),Offset(13.5f,7f),Offset(13.5f,8f),Offset(13.5f,9f),Offset(13.5f,10f),Offset(13.5f,11f),Offset(13.5f,12f),Offset(13.5f,13f),Offset(12.5f,13.5f),Offset(11.5f,13.5f),Offset(10.5f,13.5f),Offset(9.5f,13.5f),Offset(8.5f,13.5f),Offset(7.5f,13.5f),Offset(6.5f,13.5f),Offset(5.5f,13.5f),Offset(4.5f,13.5f),Offset(3.5f,13.5f),Offset(2.5f,13.5f),Offset(1.5f,13.5f),Offset(1f,12.5f),Offset(1f,11.5f),Offset(1f,10.5f),Offset(1f,9.5f),Offset(1f,8.5f),Offset(1f,7.5f),Offset(1f,6.5f),Offset(1f,5.5f),Offset(1f,4.5f),Offset(1f,3.5f),Offset(1f,2.5f),Offset(2.5f,1f),Offset(3.5f,1f),Offset(4.5f,1f),Offset(5.5f,1f),Offset(6.5f,1f))
        for (p in 0 until players) {
            val c = palette[p]
            val idx = (progress[p] % path.size).coerceIn(0,path.lastIndex)
            val pos = path[idx]
            drawCircle(c, cell*.37f, Offset(pos.x*cell,pos.y*cell))
            drawCircle(Color.White, cell*.37f, Offset(pos.x*cell,pos.y*cell), style=Stroke(2f))
        }
    }
}
