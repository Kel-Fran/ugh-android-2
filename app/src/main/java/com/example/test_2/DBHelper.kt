package com.example.test_2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.getIntOrNull
import androidx.core.database.getLongOrNull
import kotlin.time.Instant

data class Parking(
    val id: Int,
    val plate: String,
    val arrivalTime: Long,
    val departureTime: Long?,
    val fee: Int?
);

class DBHelper(context: Context) : SQLiteOpenHelper(context, "parking.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            """
            CREATE TABLE parkings(
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            plate TEXT NOT NULL,
            arrival_time INTEGER NOT NULL,
            departure_time INTEGER,
            fee INTEGER
            )
        """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        db?.execSQL("DROP TABLE IF EXISTS parkings")
        onCreate(db)
    }

    fun uniqueParking(plate: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT id FROM parkings where departure_time IS NULL AND plate = ? LIMIT 1",
            arrayOf(plate)
        ).use {
            return it.count == 0
        }
    }

    fun create(plate: String, arrivalTime: Long, departureTime: Long?, fee: Int?) {
        require(plate.isNotBlank())
        require(uniqueParking(plate))
        writableDatabase.insert("parkings", null, ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrivalTime)
            if (departureTime != null) put("departure_time", departureTime)
            if (departureTime != null) put("fee", fee)
        })
    }

    fun read(): List<Parking> {
        val res = mutableListOf<Parking>()
        readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parkings",
            null
        ).use {
            while (it.moveToNext()) res.add(
                Parking(
                    it.getInt(it.getColumnIndexOrThrow("id")),
                    it.getString(it.getColumnIndexOrThrow("plate")),
                    it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                    it.getLongOrNull(it.getColumnIndexOrThrow("departure_time")),
                    it.getIntOrNull(it.getColumnIndexOrThrow("fee")),
                )
            )
        }
        return res
    }

    fun readParked(): List<Parking> {
        val res = mutableListOf<Parking>()
        readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parkings WHERE departure_time IS NULL",
            null
        ).use {
            while (it.moveToNext()) res.add(
                Parking(
                    it.getInt(it.getColumnIndexOrThrow("id")),
                    it.getString(it.getColumnIndexOrThrow("plate")),
                    it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                    it.getLongOrNull(it.getColumnIndexOrThrow("departure_time")),
                    it.getIntOrNull(it.getColumnIndexOrThrow("fee")),
                )
            )
        }
        return res
    }

    fun readDeparted(): List<Parking> {
        val res = mutableListOf<Parking>()
        readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parkings WHERE departure_time IS NOT NULL",
            null
        ).use {
            while (it.moveToNext()) res.add(
                Parking(
                    it.getInt(it.getColumnIndexOrThrow("id")),
                    it.getString(it.getColumnIndexOrThrow("plate")),
                    it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                    it.getLongOrNull(it.getColumnIndexOrThrow("departure_time")),
                    it.getIntOrNull(it.getColumnIndexOrThrow("fee")),
                )
            )
        }
        return res
    }

    fun readOne(id: Int): Parking? {
        readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time, departure_time, fee FROM parkings WHERE id = ?",
            arrayOf(id.toString())
        ).use {
            while (it.moveToNext()) return Parking(
                it.getInt(it.getColumnIndexOrThrow("id")),
                it.getString(it.getColumnIndexOrThrow("plate")),
                it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                it.getLongOrNull(it.getColumnIndexOrThrow("departure_time")),
                it.getIntOrNull(it.getColumnIndexOrThrow("fee")),
            )
        }

        return null
    }

    fun update(id: Int, plate: String, arrivalTime: Long, departureTime: Long?, fee: Int?) {
        require(plate.isNotBlank())
        writableDatabase.update("parkings", ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrivalTime)
            if(departureTime != null) put("departure_time", departureTime)
            if(fee != null) put("fee", fee)
        }, "id = ?", arrayOf(id.toString()))
    }

    fun delete(id: Int) {
        writableDatabase.delete("parkings", "id = ?", arrayOf(id.toString()))
    }
}