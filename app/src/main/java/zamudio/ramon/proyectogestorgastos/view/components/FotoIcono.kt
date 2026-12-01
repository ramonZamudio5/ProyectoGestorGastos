package zamudio.ramon.proyectogestorgastos.view.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import java.io.File

@Composable
fun FotoIcono(
    path: String?,
    @DrawableRes respaldo: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier
){
    if(path != null && File(path).exists()){
        AsyncImage(
            model = File(path),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }else{
        Image(
            painter = painterResource(respaldo),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}