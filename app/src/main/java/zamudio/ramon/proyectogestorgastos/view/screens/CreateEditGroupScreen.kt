package zamudio.ramon.proyectogestorgastos.view.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import zamudio.ramon.proyectogestorgastos.R
import zamudio.ramon.proyectogestorgastos.model.data.ImagenesLocales
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.TipoGrupo
import zamudio.ramon.proyectogestorgastos.model.data.tiposDisponibles
import zamudio.ramon.proyectogestorgastos.view.components.BarraProgreso
import zamudio.ramon.proyectogestorgastos.view.components.GroupFormActions
import zamudio.ramon.proyectogestorgastos.view.components.GroupImagePickerCard
import zamudio.ramon.proyectogestorgastos.view.components.GroupNameImputField
import zamudio.ramon.proyectogestorgastos.view.components.GroupTypeSelectorCard

@Composable
fun CreateEditGroupScreen(
    tipos: List<TipoGrupo> = emptyList(),
    nombreInicial: String = "",
    tipoInicial: TipoGrupo? = null,
    onNavigateNext: (nombre: String, tipo: TipoGrupo) -> Unit = { _, _ -> },
    onCancel: () -> Unit = {},
    fotoInicial: String? = null,
    onFotoElegida: (String?) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            ImagenesLocales.guardarDesdeUri(context, uri)?.let(onFotoElegida)
        }
    }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) scope.launch {
            ImagenesLocales.guardarDesdeBitmap(context, bitmap)?.let(onFotoElegida)
        }
    }

    var groupName by remember { mutableStateOf(nombreInicial) }
    val tiposMostrados = tipos.ifEmpty { tiposDisponibles }
    var tipoSeleccionado by remember(tiposMostrados) {
        mutableStateOf(tipoInicial ?: tiposMostrados.first())
    }
    val isNameValid = groupName.isNotBlank() && groupName.length <= 30
    val nameError = if (groupName.isBlank()) {
        stringResource(R.string.group_name_required)
    } else {
        null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize().background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp)
    ) {
        // Barra de progreso (Paso 1 de 2)
        item {
            BarraProgreso(1, 2)
        }

        // 1. Selector de Foto Real / Ícono
        item {
            GroupImagePickerCard(
                fotoPath = fotoInicial,
                onTakePhotoClick = { camara.launch(null) },
                onGalleryClick = {
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemovePhotoClick = { onFotoElegida(null) }
            )
        }

        // 2. Input del Nombre del Grupo con contador
        item {
            GroupNameImputField(
                value = groupName,
                onValueChange = { groupName = it },
                maxLength = 30,
                errorMessage = nameError
            )
        }
        // 3. Tarjeta de selección de tipo de grupo encapsulada
        item {
            GroupTypeSelectorCard(
                tipos = tiposMostrados,
                initialSelectedId = tipoSeleccionado.id,
                onTipoSelected = { tipoSeleccionado = it }
            )
        }

        // 4. Botones de acción inferiores
        item {
            GroupFormActions(
                onNextClick = { if (isNameValid) onNavigateNext(groupName.trim(), tipoSeleccionado) },
                onCancelClick = onCancel,
                nextEnabled = isNameValid
            )
        }

    }
}

@Preview
@Composable
fun CreateEditGroupScreenPreview() {
    CreateEditGroupScreen()
}
