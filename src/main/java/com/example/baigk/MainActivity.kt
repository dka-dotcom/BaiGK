package com.example.baigk

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                AppNavigation()
            }
        }
    }
}
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignUpScreen(navController) }
        composable("product") { ProductScreen() }
    }
}
@Composable
fun LoginScreen(navController: NavHostController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Đăng nhập", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Mật khẩu") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty()) {
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener {
                                if (it.isSuccessful) {
                                    Toast.makeText(context, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                                    navController.navigate("product") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show()
                                }
                            }
                    } else {
                        Toast.makeText(context, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Đăng nhập")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Chưa có tài khoản? Đăng ký ngay",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { navController.navigate("signup") }
            )
        }
    }
}

@Composable
fun SignUpScreen(navController: NavHostController) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Đăng ký tài khoản", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Mật khẩu") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = confirm, onValueChange = { confirm = it },
                label = { Text("Nhập lại mật khẩu") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (email.isNotEmpty() && password.isNotEmpty() && confirm.isNotEmpty()) {
                        if (password == confirm) {
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        Toast.makeText(context, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show()
                                        // ✅ Quay lại màn đăng nhập
                                        navController.navigate("login") {
                                            popUpTo("signup") { inclusive = true }
                                        }
                                    } else {
                                        Toast.makeText(context, "Lỗi: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        } else {
                            Toast.makeText(context, "Mật khẩu không trùng khớp!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Đăng ký")
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Đã có tài khoản? Đăng nhập ngay",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { navController.navigate("login") }
            )
        }
    }
}

@Composable
fun ProductScreen() {
    val context = LocalContext.current
    ProductUI(context)
}

@Composable
fun ProductUI(context: Context) {
    val db = FirebaseFirestore.getInstance()
    val productList = remember { mutableStateListOf<Product?>() }

    // Lắng nghe thay đổi realtime từ Firestore
    DisposableEffect(Unit) {
        val listener = db.collection("Products")
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                if (snapshot != null) {
                    productList.clear()
                    for (doc in snapshot.documents) {
                        val p = doc.toObject(Product::class.java)
                        p?.id = doc.id
                        productList.add(p)
                    }
                }
            }
        onDispose { listener.remove() }
    }

    // Biến để nhập sản phẩm mới
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Thêm sản phẩm", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên sản phẩm") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Giá sản phẩm") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Loại sản phẩm") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("URL hình ảnh") })
        Spacer(modifier = Modifier.height(8.dp))

        if (imageUrl.isNotEmpty()) {
            Image(
                painter = rememberAsyncImagePainter(imageUrl),
                contentDescription = "Ảnh sản phẩm",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                val priceValue = price.toDoubleOrNull()
                if (name.isEmpty() || priceValue == null || type.isEmpty()) {
                    Toast.makeText(context, "Vui lòng nhập đủ thông tin hợp lệ", Toast.LENGTH_SHORT).show()
                } else {
                    val product = hashMapOf(
                        "name" to name,
                        "price" to priceValue,
                        "type" to type,
                        "imageUrl" to imageUrl
                    )
                    db.collection("Products").add(product)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Đã thêm sản phẩm", Toast.LENGTH_SHORT).show()
                            name = ""; price = ""; type = ""; imageUrl = ""
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Lỗi khi thêm sản phẩm", Toast.LENGTH_SHORT).show()
                        }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Thêm sản phẩm")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Divider(color = Color.Gray, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        Text("Danh sách sản phẩm", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(productList) { item ->
                if (item != null) {
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Ảnh sản phẩm
                            if (!item.imageUrl.isNullOrEmpty()) {
                                Image(
                                    painter = rememberAsyncImagePainter(item.imageUrl),
                                    contentDescription = "Ảnh sản phẩm",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Thông tin sản phẩm
                            Text(item.name ?: "", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Giá: ${item.price} VNĐ", fontSize = 15.sp)
                            Text("Loại: ${item.type}", fontSize = 14.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Hàng nút chức năng
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Button(
                                    onClick = {
                                        val id = item.id
                                        if (id.isNullOrEmpty()) {
                                            Toast.makeText(context, "ID sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val intent = Intent(context, UpdateProduct::class.java).apply {
                                            putExtra("id", id)
                                            putExtra("name", item.name ?: "")
                                            // price is Double in model — pass as Double
                                            putExtra("price", (item.price ?: 0.0))
                                            putExtra("type", item.type ?: "")
                                            putExtra("imageUrl", item.imageUrl ?: "")
                                        }
                                        context.startActivity(intent)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                ) {
                                    Text("Chỉnh sửa", color = Color.White)
                                }

                                Button(
                                    onClick = {
                                        // 👉 Xóa sản phẩm trong Firestore
                                        val db = FirebaseFirestore.getInstance()
                                        item.id?.let { id ->
                                            db.collection("Products").document(id).delete()
                                                .addOnSuccessListener {
                                                    Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                                                }
                                                .addOnFailureListener {
                                                    Toast.makeText(context, "Lỗi khi xóa sản phẩm", Toast.LENGTH_SHORT).show()
                                                }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                                ) {
                                    Text("Xóa", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}

fun addProductToFirebase(
    id: String,
    name: String,
    price: Double,
    type: String,
    imageUrl: String,
    context: Context
) {
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    val dbProducts: CollectionReference = db.collection("Products")

    val product = Product(id, name, price, type, imageUrl)

    dbProducts.add(product)
        .addOnSuccessListener {
            Toast.makeText(context, "Đã thêm sản phẩm vào Firestore", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener { e ->
            Toast.makeText(context, "Thêm thất bại: $e", Toast.LENGTH_SHORT).show()
        }
}
