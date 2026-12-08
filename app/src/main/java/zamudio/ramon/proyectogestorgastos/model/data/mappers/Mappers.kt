package zamudio.ramon.proyectogestorgastos.model.data.mappers

import androidx.room.TypeConverter
import java.time.LocalDate

class Mappers {
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }

    @TypeConverter
    fun toLocalDate(epochDay: Long?): LocalDate? {
        return epochDay?.let { LocalDate.ofEpochDay(it) }
    }
}