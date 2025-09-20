package com.example.futbolistas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.futbolistas.ui.theme.FutbolistasTheme
import com.google.firebase.database.*

data class Futbolista(val nombre: String = "", val equipo: String = "")

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Referencia a la base de datos
        val database = FirebaseDatabase.getInstance()
        val myRef = database.getReference("futbolistas")

        // Escribir datos iniciales (puedes comentar esto después)
        val jugadores = listOf(
            Futbolista("Lionel Messi", "Inter Miami"),
            Futbolista("Cristiano Ronaldo", "Al Nassr"),
            Futbolista("Kylian Mbappé", "Real Madrid"),
            Futbolista("Neymar Jr", "Al-Hilal"),
            Futbolista("Erling Haaland", "Manchester City")
        )
        myRef.setValue(jugadores)

        setContent {
            FutbolistasTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        TopAppBar(
                            title = { Text("Lista de Futbolistas") },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xFF1DB954),
                                titleContentColor = Color.White
                            )
                        )
                    }
                ) { innerPadding ->
                    ListaFutbolistas(
                        modifier = Modifier.padding(innerPadding),
                        dbRef = myRef
                    )
                }
            }
        }
    }
}

@Composable
fun ListaFutbolistas(modifier: Modifier = Modifier, dbRef: DatabaseReference) {
    var futbolistas by remember { mutableStateOf(listOf<Futbolista>()) }

    // Escuchar cambios en Firebase
    LaunchedEffect(Unit) {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val lista = mutableListOf<Futbolista>()
                for (child in snapshot.children) {
                    val jugador = child.getValue(Futbolista::class.java)
                    if (jugador != null) lista.add(jugador)
                }
                futbolistas = lista
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(futbolistas) { jugador ->
            TarjetaFutbolista(jugador)
        }
    }
}

@Composable
fun TarjetaFutbolista(futbolista: Futbolista) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF121212),
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = futbolista.nombre,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1DB954)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = futbolista.equipo,
                fontSize = 16.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewListaFutbolistas() {
    FutbolistasTheme {
        ListaFutbolistas(dbRef = FirebaseDatabase.getInstance().reference)
    }
}
