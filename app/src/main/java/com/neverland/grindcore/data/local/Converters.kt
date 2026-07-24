package com.neverland.grindcore.data.local

import androidx.room.TypeConverter
import com.neverland.grindcore.domain.BlockingLevel
import com.neverland.grindcore.domain.PulseMode

class Converters {
    @TypeConverter fun pulseToString(value: PulseMode): String = value.name
    @TypeConverter fun stringToPulse(value: String): PulseMode = PulseMode.valueOf(value)
    @TypeConverter fun blockingToString(value: BlockingLevel): String = value.name
    @TypeConverter fun stringToBlocking(value: String): BlockingLevel = BlockingLevel.fromStored(value)
}
