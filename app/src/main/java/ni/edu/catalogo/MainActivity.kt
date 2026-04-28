package ni.edu.catalogo

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import coil.compose.AsyncImage

// --- 📦 MODELO ---
data class Producto(
    val id: Int,
    var nombre: String,
    var precio: String,
    var descripcion: String,
    var imagenUrl: String
)

// --- 🎨 COLORES ---
private val BlueAccent = Color(0xFF007BFF)
private val DarkBg = Color(0xFF0A0A0A)

@Composable
fun AppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(primary = BlueAccent, background = DarkBg, surface = Color(0xFF161616))
    } else {
        lightColorScheme(primary = BlueAccent, background = Color(0xFFF0F2F5), surface = Color.White)
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            AppTheme(darkTheme = isDarkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation(isDarkTheme) { isDarkTheme = !isDarkTheme }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(isDark: Boolean, onThemeToggle: () -> Unit) {
    val navController = rememberNavController()
    val productos = remember { mutableStateListOf(*catalogoInicial.toTypedArray()) }

    // Datos de Jorge Rafael (Centralizados)
    var nombreUsr by remember { mutableStateOf("Jorge Rafael Cubillo Navarro") }
    var carreraUsr by remember { mutableStateOf("Ingeniería en Sistemas - UAM") }
    var avatarUsr by remember { mutableStateOf("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=400") }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController, productos, isDark, onThemeToggle, nombreUsr)
        }
        composable("detail/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
            DetailScreen(navController, id, productos)
        }
        composable("profile") {
            UserProfileScreen(navController, nombreUsr, { nombreUsr = it }, carreraUsr, { carreraUsr = it }, avatarUsr, { avatarUsr = it })
        }
        composable("admin") { AdminPanelScreen(navController, productos) }
    }
}

// --- 📱 PANTALLA: HOME ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, productos: androidx.compose.runtime.snapshots.SnapshotStateList<Producto>, isDark: Boolean, onThemeToggle: () -> Unit, userName: String) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CATÁLOGO", fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("profile") }) {
                        Icon(Icons.Rounded.AccountCircle, null, tint = BlueAccent, modifier = Modifier.size(32.dp))
                    }
                },
                actions = {
                    IconButton(onClick = onThemeToggle) { Icon(if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, null) }
                    IconButton(onClick = { navController.navigate("admin") }) { Icon(Icons.Rounded.Dashboard, null, tint = BlueAccent) }
                }
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = BlueAccent,
                contentColor = Color.White,
                shape = RoundedCornerShape(24.dp)
            ) { Icon(Icons.Default.Add, null, modifier = Modifier.size(32.dp)) }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Bienvenido,", fontSize = 16.sp, color = Color.Gray)
                    Text(userName.split(" ")[0], fontSize = 32.sp, fontWeight = FontWeight.Black)
                }
            }

            items(productos) { prod ->
                ProductCard(prod) { navController.navigate("detail/${prod.id}") }
            }
            item { Spacer(modifier = Modifier.height(100.dp)) }
        }
    }

    if (showAddDialog) {
        ProductDialog(null, { showAddDialog = false }, { productos.add(it.copy(id = (productos.maxOfOrNull { it.id } ?: 0) + 1)) })
    }
}

@Composable
fun ProductCard(prod: Producto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = prod.imagenUrl, contentDescription = null,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(prod.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = BlueAccent.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                    Text("$${prod.precio}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = BlueAccent, fontWeight = FontWeight.Black)
                }
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = Color.Gray.copy(alpha = 0.4f))
        }
    }
}

// --- 📱 PANTALLA: PERFIL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(navController: NavController, nombre: String, onNombre: (String) -> Unit, carrera: String, onCarrera: (String) -> Unit, avatar: String, onAvatar: (String) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { onAvatar(it.toString()) } }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi Perfil", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Rounded.ArrowBack, null) } }) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.BottomEnd) {
                AsyncImage(avatar, null, Modifier.size(140.dp).clip(CircleShape).border(4.dp, BlueAccent, CircleShape), contentScale = ContentScale.Crop)
                SmallFloatingActionButton(onClick = { launcher.launch("image/*") }, containerColor = BlueAccent, shape = CircleShape) {
                    Icon(Icons.Default.Edit, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(40.dp))
            OutlinedTextField(value = nombre, onValueChange = onNombre, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = carrera, onValueChange = onCarrera, label = { Text("Especialidad") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
        }
    }
}

// --- 📱 PANTALLA: ADMIN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(navController: NavController, productos: androidx.compose.runtime.snapshots.SnapshotStateList<Producto>) {
    var editItem by remember { mutableStateOf<Producto?>(null) }
    val totalVal = productos.sumOf { it.precio.toDoubleOrNull() ?: 0.0 }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Inventario") }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Rounded.ArrowBack, null) } }) }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp)) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp).clip(RoundedCornerShape(32.dp)).background(Brush.horizontalGradient(listOf(BlueAccent, Color(0xFF00C6FF)))).padding(24.dp)) {
                    Column {
                        Text("VALOR TOTAL", color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("$${String.format("%.2f", totalVal)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                        Text("${productos.size} productos registrados", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                    }
                }
            }
            items(productos) { prod ->
                ListItem(
                    headlineContent = { Text(prod.nombre, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("$${prod.precio}", color = BlueAccent, fontWeight = FontWeight.Black) },
                    leadingContent = { AsyncImage(prod.imagenUrl, null, Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { editItem = prod }) { Icon(Icons.Default.Edit, null, tint = BlueAccent) }
                            IconButton(onClick = { productos.remove(prod) }) { Icon(Icons.Default.Delete, null, tint = Color(0xFFFF4444)) }
                        }
                    }
                )
            }
        }
    }

    if (editItem != null) {
        ProductDialog(editItem, { editItem = null }, { nuevo ->
            val idx = productos.indexOfFirst { it.id == editItem!!.id }
            if (idx != -1) productos[idx] = nuevo
            editItem = null
        })
    }
}

// --- 🛠️ DIÁLOGO ---
@Composable
fun ProductDialog(prod: Producto?, onDismiss: () -> Unit, onSave: (Producto) -> Unit) {
    var n by remember { mutableStateOf(prod?.nombre ?: "") }
    var p by remember { mutableStateOf(prod?.precio ?: "") }
    var u by remember { mutableStateOf(prod?.imagenUrl ?: "") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { u = it.toString() } }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = { if(n.isNotBlank() && p.toDoubleOrNull() != null) onSave(Producto(prod?.id ?: 0, n, p, "", u)) }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        shape = RoundedCornerShape(28.dp),
        title = { Text(if(prod == null) "Nuevo Registro" else "Editar Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(value = n, onValueChange = { n = it }, label = { Text("Nombre") }, shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text("Precio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(12.dp))
                OutlinedTextField(value = u, onValueChange = { u = it }, label = { Text("URL Imagen") }, shape = RoundedCornerShape(12.dp))
                FilledTonalButton(onClick = { launcher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Subir Foto")
                }
            }
        }
    )
}

// --- 📱 DETALLE ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(navController: NavController, id: Int?, productos: List<Producto>) {
    val prod = productos.find { it.id == id } ?: return
    Scaffold(
        topBar = { TopAppBar(title = {}, navigationIcon = { IconButton(onClick = {navController.popBackStack()}) { Icon(Icons.Rounded.ArrowBack, null) } }) }
    ) { p ->
        Column(Modifier.padding(p).padding(24.dp).verticalScroll(rememberScrollState())) {
            AsyncImage(prod.imagenUrl, null, Modifier.fillMaxWidth().height(350.dp).clip(RoundedCornerShape(40.dp)), contentScale = ContentScale.Crop)
            Spacer(Modifier.height(32.dp))
            Text(prod.nombre, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Text("$${prod.precio}", fontSize = 28.sp, color = BlueAccent, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(24.dp))
            Text("Acerca de este producto", fontWeight = FontWeight.Bold, color = BlueAccent, fontSize = 18.sp)
            Text("Este artículo premium de nuestra selección exclusiva en UAM garantiza la mejor calidad y diseño para el usuario moderno.", lineHeight = 26.sp, color = Color.Gray, fontSize = 16.sp)
        }
    }
}

val catalogoInicial = listOf(
    Producto(1, "Nautica Voyage", "35.00", "", "https://images.unsplash.com/photo-1594035910387-fea47794261f?w=600"),
    Producto(2, "Cartier Panthère", "120.00", "", "https://images.unsplash.com/photo-1541643600914-78b084683601?w=600"),
    Producto(3, "New Era 59FIFTY", "48.00", "", "https://images.unsplash.com/photo-1588850561407-ed78c282e89b?w=600")
)