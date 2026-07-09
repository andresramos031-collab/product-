package com.cardcheck.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.cardcheck.app.ui.AddCardState
import com.cardcheck.app.ui.CardCheckViewModel
import com.cardcheck.app.util.ImageStore

@Composable
fun AddCardScreen(
    viewModel: CardCheckViewModel,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val addState by viewModel.addCardState.collectAsState()

    var companyName by remember { mutableStateOf("") }
    var distributorName by remember { mutableStateOf("") }
    var imagePath by remember { mutableStateOf<String?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) imagePath = ImageStore.persist(context, uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCaptureUri
        if (success && uri != null) imagePath = ImageStore.persist(context, uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = ImageStore.newCaptureFile(context)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCaptureUri = uri
            cameraLauncher.launch(uri)
        }
    }

    LaunchedEffect(addState) {
        if (addState is AddCardState.Saved) {
            viewModel.resetAddCardState()
            onSaved()
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Add a product card", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Photograph or pick a company's product list. We'll read it on-device.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        OutlinedTextField(
            value = companyName,
            onValueChange = { companyName = it },
            label = { Text("Company (who sells it)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = distributorName,
            onValueChange = { distributorName = it },
            label = { Text("Distributor") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            OutlinedButton(onClick = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) }) {
                Text("Take photo")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) {
                Text("Choose from gallery")
            }
        }

        imagePath?.let { path ->
            Spacer(modifier = Modifier.height(16.dp))
            AsyncImage(
                model = path,
                contentDescription = "Selected card",
                modifier = Modifier.fillMaxWidth().size(220.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = addState) {
            is AddCardState.RecognizingText -> {
                Row {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                    Text("Reading card…", modifier = Modifier.padding(start = 8.dp))
                }
            }
            is AddCardState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error)
            }
            else -> {}
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                imagePath?.let { viewModel.addCard(companyName.trim(), distributorName.trim(), it) }
            },
            enabled = companyName.isNotBlank() && distributorName.isNotBlank() &&
                imagePath != null && addState !is AddCardState.RecognizingText,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save card")
        }
    }
}
