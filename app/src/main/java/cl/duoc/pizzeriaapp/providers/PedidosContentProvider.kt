package cl.duoc.pizzeriaapp.providers

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

import cl.duoc.pizzeriaapp.PizzeriaContainer

class PedidosContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "cl.duoc.pizzeriaapp.pedidos"

        val CONTENT_URI: Uri =
            Uri.parse("content://$AUTHORITY/pedidos")

        private const val TODOS_LOS_PEDIDOS = 1
        private const val PEDIDO_POR_ID = 2

        private val COLUMNAS = arrayOf(
            "_id",
            "cliente",
            "estado",
            "cantidad",
            "total"
        )

        private val uriMatcher =
            UriMatcher(UriMatcher.NO_MATCH).apply {

                addURI(
                    AUTHORITY,
                    "pedidos",
                    TODOS_LOS_PEDIDOS
                )

                addURI(
                    AUTHORITY,
                    "pedidos/#",
                    PEDIDO_POR_ID
                )
            }
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {

        require(
            selection == null &&
                    selectionArgs == null &&
                    sortOrder == null
        ) {
            "Esta versión no admite filtros adicionales."
        }

        val pedidos =
            PizzeriaContainer.repository.obtenerPedidos()

        val resultado = when (uriMatcher.match(uri)) {

            TODOS_LOS_PEDIDOS -> pedidos

            PEDIDO_POR_ID -> {
                val idPedido = ContentUris.parseId(uri).toInt()

                pedidos.filter {
                    it.idPedido == idPedido
                }
            }

            else -> {
                throw IllegalArgumentException(
                    "URI de pedidos no reconocida: $uri"
                )
            }
        }

        val columnas = projection ?: COLUMNAS

        require(columnas.all { it in COLUMNAS }) {
            "La consulta contiene columnas no permitidas."
        }

        val cursor = MatrixCursor(
            columnas,
            resultado.size
        )

        resultado.forEach { pedido ->

            val valores = mapOf<String, Any>(
                "_id" to pedido.idPedido,
                "cliente" to pedido.nombreCliente,
                "estado" to pedido.estado.descripcion,
                "cantidad" to pedido.cantidad,
                "total" to pedido.total
            )

            cursor.addRow(
                columnas.map { columna ->
                    valores[columna]
                }.toTypedArray()
            )
        }

        return cursor
    }

    override fun getType(uri: Uri): String {

        return when (uriMatcher.match(uri)) {

            TODOS_LOS_PEDIDOS ->
                "vnd.android.cursor.dir/vnd.cl.duoc.pizzeriaapp.pedido"

            PEDIDO_POR_ID ->
                "vnd.android.cursor.item/vnd.cl.duoc.pizzeriaapp.pedido"

            else ->
                throw IllegalArgumentException(
                    "URI desconocida: $uri"
                )
        }
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri? {
        throw UnsupportedOperationException(
            "El proveedor es de solo lectura."
        )
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "No se permite modificar pedidos."
        )
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        throw UnsupportedOperationException(
            "No se permite eliminar pedidos."
        )
    }
}
