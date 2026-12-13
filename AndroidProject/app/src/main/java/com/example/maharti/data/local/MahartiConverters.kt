package com.example.maharti.data.local

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

class MahartiConverters {
    @TypeConverter
    fun localDateToString(value: LocalDate): String = value.toString()

    @TypeConverter
    fun stringToLocalDate(value: String): LocalDate = LocalDate.parse(value)

    @TypeConverter
    fun localTimeToString(value: LocalTime): String = value.toString()

    @TypeConverter
    fun stringToLocalTime(value: String): LocalTime = LocalTime.parse(value)

    @TypeConverter
    fun skillTypeToString(value: SkillType): String = value.name

    @TypeConverter
    fun stringToSkillType(value: String): SkillType = SkillType.valueOf(value)

    @TypeConverter
    fun requestStatusToString(value: RequestStatus): String = value.name

    @TypeConverter
    fun stringToRequestStatus(value: String): RequestStatus = RequestStatus.valueOf(value)

    @TypeConverter
    fun sessionStatusToString(value: SessionStatus): String = value.name

    @TypeConverter
    fun stringToSessionStatus(value: String): SessionStatus = SessionStatus.valueOf(value)
}
