package com.example.baigk

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.baigk.ui.theme.BaiGKTheme
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
class UpdateProduct : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Lấy extras an toàn
        val id = intent?.getStringExtra("id")
        val name = intent?.getStringExtra("name") ?: ""
        val price = intent?.let { it.getDoubleExtra("price", 0.0) } ?: 0.0
        val type = intent?.getStringExtra("type") ?: ""
        val imageUrl = intent?.getStringExtra("imageUrl") ?: ""

        setContent {
            BaiGKTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        text = "Cập nhật sản phẩm",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    ) { innerPadding ->
                        UpdateProductUI(
                            context = this,
                            id = id,
                            name = name,
                            price = price,
                            type = type,
                            imageUrl = imageUrl,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UpdateProductUI(
    context: Context,
    id: String?,
    name: String?,
    price: Double?,
    type: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    val db = FirebaseFirestore.getInstance()

    var productName by remember { mutableStateOf(name ?: "") }
    var productPrice by remember { mutableStateOf(price?.toString() ?: "") }
    var productType by remember { mutableStateOf(type ?: "") }
    var imgUrl by remember { mutableStateOf(imageUrl ?: "") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Tên sản phẩm") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = productType, onValueChange = { productType = it }, label = { Text("Loại sản phẩm") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = productPrice, onValueChange = { productPrice = it }, label = { Text("Giá sản phẩm") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = imgUrl, onValueChange = { imgUrl = it }, label = { Text("Link ảnh") }, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(12.dp))
        if (imgUrl.isNotEmpty()) {
            Image(painter = rememberAsyncImagePainter(imgUrl), contentDescription = "Ảnh", modifier = Modifier.fillMaxWidth().height(200.dp))
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                // Cancel -> finish
                if (context is Activity) context.finish()
            }) {
                Text("Hủy")
            }

            Button(onClick = {
                // Validate
                if (TextUtils.isEmpty(productName) || TextUtils.isEmpty(productType) || TextUtils.isEmpty(productPrice)) {
                    Toast.makeText(context, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val priceDouble = productPrice.toDoubleOrNull()
                if (priceDouble == null) {
                    Toast.makeText(context, "Giá phải là số", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (id.isNullOrEmpty()) {
                    Toast.makeText(context, "ID sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val updated = Product(id = id, name = productName, price = priceDouble, type = productType, imageUrl = imgUrl)
                db.collection("Products").document(id)
                    .set(updated)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                        if (context is Activity) context.finish() // quay lại danh sách
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Lỗi khi cập nhật: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                Text("Lưu", color = Color.White)
            }

            Button(onClick = {
                if (id.isNullOrEmpty()) {
                    Toast.makeText(context, "ID sản phẩm không hợp lệ", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                // Xóa sản phẩm
                db.collection("Products").document(id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                        if (context is Activity) context.finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Lỗi khi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))) {
                Text("Xóa", color = Color.White)
            }
        }
    }
}
