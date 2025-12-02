package com.example.tiendaropaapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CarritoDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tienda_ropa.db"
        private const val DATABASE_VERSION = 1

        // Nombre de la tabla
        private const val TABLE_CARRITO = "carrito"

        // Columnas
        private const val COLUMN_ID = "id"
        private const val COLUMN_ID_PRODUCTO = "id_producto"
        private const val COLUMN_NOMBRE_PRODUCTO = "nombre_producto"
        private const val COLUMN_PRECIO = "precio"
        private const val COLUMN_CANTIDAD = "cantidad"
        private const val COLUMN_TALLA = "talla"
        private const val COLUMN_COLOR = "color"
        private const val COLUMN_IMAGEN_URL = "imagen_url"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_CARRITO (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_ID_PRODUCTO INTEGER NOT NULL,
                $COLUMN_NOMBRE_PRODUCTO TEXT NOT NULL,
                $COLUMN_PRECIO REAL NOT NULL,
                $COLUMN_CANTIDAD INTEGER NOT NULL,
                $COLUMN_TALLA TEXT,
                $COLUMN_COLOR TEXT,
                $COLUMN_IMAGEN_URL TEXT
            )
        """.trimIndent()

        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CARRITO")
        onCreate(db)
    }

    // Agregar producto al carrito
    fun agregarAlCarrito(item: CarritoItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID_PRODUCTO, item.idProducto)
            put(COLUMN_NOMBRE_PRODUCTO, item.nombreProducto)
            put(COLUMN_PRECIO, item.precio)
            put(COLUMN_CANTIDAD, item.cantidad)
            put(COLUMN_TALLA, item.talla)
            put(COLUMN_COLOR, item.color)
            put(COLUMN_IMAGEN_URL, item.imagenUrl)
        }
        return db.insert(TABLE_CARRITO, null, values)
    }

    // Obtener todos los items del carrito
    fun obtenerCarrito(): List<CarritoItem> {
        val lista = mutableListOf<CarritoItem>()
        val db = readableDatabase
        val cursor = db.query(TABLE_CARRITO, null, null, null, null, null, null)

        with(cursor) {
            while (moveToNext()) {
                val item = CarritoItem(
                    id = getInt(getColumnIndexOrThrow(COLUMN_ID)),
                    idProducto = getInt(getColumnIndexOrThrow(COLUMN_ID_PRODUCTO)),
                    nombreProducto = getString(getColumnIndexOrThrow(COLUMN_NOMBRE_PRODUCTO)),
                    precio = getDouble(getColumnIndexOrThrow(COLUMN_PRECIO)),
                    cantidad = getInt(getColumnIndexOrThrow(COLUMN_CANTIDAD)),
                    talla = getString(getColumnIndexOrThrow(COLUMN_TALLA)),
                    color = getString(getColumnIndexOrThrow(COLUMN_COLOR)),
                    imagenUrl = getString(getColumnIndexOrThrow(COLUMN_IMAGEN_URL))
                )
                lista.add(item)
            }
        }
        cursor.close()
        return lista
    }

    // Actualizar cantidad de un item
    fun actualizarCantidad(id: Int, nuevaCantidad: Int): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_CANTIDAD, nuevaCantidad)
        }
        return db.update(TABLE_CARRITO, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Eliminar un item del carrito
    fun eliminarItem(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_CARRITO, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Vaciar todo el carrito
    fun vaciarCarrito(): Int {
        val db = writableDatabase
        return db.delete(TABLE_CARRITO, null, null)
    }

    // Obtener total del carrito
    fun obtenerTotal(): Double {
        var total = 0.0
        val carrito = obtenerCarrito()
        carrito.forEach { item ->
            total += item.precio * item.cantidad
        }
        return total
    }
}