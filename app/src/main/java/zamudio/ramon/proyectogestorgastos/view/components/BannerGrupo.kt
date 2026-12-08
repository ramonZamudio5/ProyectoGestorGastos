package zamudio.ramon.proyectogestorgastos.view.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import zamudio.ramon.proyectogestorgastos.view.preview.grupos
import zamudio.ramon.proyectogestorgastos.model.data.database.entity.Grupo
import zamudio.ramon.proyectogestorgastos.ui.theme.Purple80
import zamudio.ramon.proyectogestorgastos.ui.theme.Typography

@Composable
fun ColumnaGrupos(grupos: List<Grupo>){
    LazyColumn(Modifier.background(MaterialTheme.colorScheme.secondary)){
        items(grupos){
                it ->BannerGrupo(it)
        }
    }
}

@Composable
fun BannerGrupo(grupo: Grupo){
    Row(modifier = Modifier.fillMaxWidth().padding(10.dp)
        .background(MaterialTheme.colorScheme.secondary), verticalAlignment = Alignment.CenterVertically){
        Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center){
            Box(Modifier.background(color= Purple80, shape = CircleShape).size(60.dp))
            Image(painterResource(grupo.fotoUrl?.toInt() ?: 0), contentDescription = "${grupo.nombre} imagen", Modifier.size(50.dp))
        }
        Column(Modifier.padding(5.dp)) {
            Text(grupo.nombre, style= Typography.titleLarge)
            Text(grupo.descripcion, style= Typography.labelMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BannerGrupoPreview(){
    ColumnaGrupos(grupos)
}
