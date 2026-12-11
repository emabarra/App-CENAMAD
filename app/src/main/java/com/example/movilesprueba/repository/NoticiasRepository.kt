package com.example.movilesprueba.repository

import com.example.movilesprueba.data.preferences.UserPreferences
import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import com.example.movilesprueba.remote.ApiService
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

data class ResultadoNoticias(
    val noticias: List<Noticia>,
    val desdeCache: Boolean = false
)

data class ResultadoDetalleNoticia(
    val noticia: Noticia,
    val desdeCache: Boolean = false
)

data class ResultadoMutacionNoticia(
    val noticia: Noticia,
    val sincronizadoConServidor: Boolean,
    val mensaje: String
)

data class ResultadoEliminacionNoticia(
    val sincronizadoConServidor: Boolean,
    val mensaje: String
)

interface NoticiasRepository {
    val cambios: Flow<Unit>
        get() = emptyFlow()

    suspend fun obtenerNoticias(): List<Noticia>

    suspend fun obtenerNoticiasConEstado(): ResultadoNoticias =
        ResultadoNoticias(noticias = obtenerNoticias(), desdeCache = false)

    suspend fun obtenerNoticiaPorId(id: Int): ResultadoDetalleNoticia {
        val encontrada = obtenerNoticias().find { it.id == id }
            ?: throw NoSuchElementException("No se encontró la noticia #$id")
        return ResultadoDetalleNoticia(noticia = encontrada, desdeCache = false)
    }

    suspend fun crearNoticia(request: NoticiaRequest): ResultadoMutacionNoticia {
        throw UnsupportedOperationException("Creación de noticias no implementada")
    }

    suspend fun actualizarNoticia(id: Int, request: NoticiaRequest): ResultadoMutacionNoticia {
        throw UnsupportedOperationException("Actualización de noticias no implementada")
    }

    suspend fun eliminarNoticia(id: Int): ResultadoEliminacionNoticia {
        throw UnsupportedOperationException("Eliminación de noticias no implementada")
    }
}

class NoticiasRepositoryImpl(
    private val api: ApiService,
    private val userPreferences: UserPreferences? = null,
    private val gson: Gson = Gson()
) : NoticiasRepository {

    private val _cambios = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    override val cambios: Flow<Unit> = _cambios.asSharedFlow()

    private val listType = object : TypeToken<List<Noticia>>() {}.type

    override suspend fun obtenerNoticias(): List<Noticia> {
        val remotos = api.obtenerNoticias()
        if (userPreferences == null) return remotos

        userPreferences.saveCachedNoticiasJson(gson.toJson(remotos))
        return combinarConLocal(remotos)
    }

    override suspend fun obtenerNoticiasConEstado(): ResultadoNoticias {
        return try {
            val lista = obtenerNoticias()
            ResultadoNoticias(noticias = lista, desdeCache = false)
        } catch (e: IOException) {
            cargarDesdeCacheOSinoLanzar(e)
        } catch (e: HttpException) {
            cargarDesdeCacheOSinoLanzar(e)
        }
    }

    override suspend fun obtenerNoticiaPorId(id: Int): ResultadoDetalleNoticia {
        return try {
            val remota = api.obtenerNoticiaPorId(id)
            if (userPreferences != null) {
                actualizarEnCache(remota)
            }
            ResultadoDetalleNoticia(noticia = remota, desdeCache = false)
        } catch (e: IOException) {
            buscarDetalleEnCacheOSinoLanzar(id, e)
        } catch (e: HttpException) {
            buscarDetalleEnCacheOSinoLanzar(id, e)
        }
    }

    override suspend fun crearNoticia(request: NoticiaRequest): ResultadoMutacionNoticia {
        return try {
            val creada = api.crearNoticia(request)
            if (userPreferences != null) {
                val cacheActual = leerCache().toMutableList()
                cacheActual.removeAll { it.id == creada.id }
                cacheActual.add(0, creada)
                userPreferences.saveCachedNoticiasJson(gson.toJson(cacheActual))
            }
            _cambios.tryEmit(Unit)
            ResultadoMutacionNoticia(
                noticia = creada,
                sincronizadoConServidor = true,
                mensaje = "Noticia #${creada.id} publicada en Xano."
            )
        } catch (e: Exception) {
            if (e !is IOException && e !is HttpException) throw e
            val locales = leerLocales().toMutableList()
            val cache = leerCache()
            val maxId = (locales + cache).maxOfOrNull { it.id } ?: 100
            val localNoticia = Noticia(
                id = maxOf(101, maxId + 1),
                categoria = request.categoria,
                fecha = request.fecha,
                titulo = request.titulo,
                descripcion = request.descripcion,
                contenidoCompleto = request.contenidoCompleto
            )
            locales.add(0, localNoticia)
            guardarLocales(locales)
            _cambios.tryEmit(Unit)
            val detalleError = if (e is HttpException) "HTTP ${e.code()}" else "sin conexión"
            ResultadoMutacionNoticia(
                noticia = localNoticia,
                sincronizadoConServidor = false,
                mensaje = "Guardada localmente ($detalleError al contactar POST /noticia)."
            )
        }
    }

    override suspend fun actualizarNoticia(
        id: Int,
        request: NoticiaRequest
    ): ResultadoMutacionNoticia {
        return try {
            val actualizada = api.actualizarNoticia(id, request)
            if (userPreferences != null) {
                actualizarEnCache(actualizada)
                val localesRestantes = leerLocales().filterNot { it.id == id }
                guardarLocales(localesRestantes)
            }
            _cambios.tryEmit(Unit)
            ResultadoMutacionNoticia(
                noticia = actualizada,
                sincronizadoConServidor = true,
                mensaje = "Noticia #$id actualizada en Xano."
            )
        } catch (e: Exception) {
            if (e !is IOException && e !is HttpException) throw e
            val actualizadaLocal = Noticia(
                id = id,
                categoria = request.categoria,
                fecha = request.fecha,
                titulo = request.titulo,
                descripcion = request.descripcion,
                contenidoCompleto = request.contenidoCompleto
            )
            val locales = leerLocales().toMutableList()
            val idx = locales.indexOfFirst { it.id == id }
            if (idx >= 0) {
                locales[idx] = actualizadaLocal
            } else {
                locales.add(0, actualizadaLocal)
            }
            guardarLocales(locales)
            _cambios.tryEmit(Unit)
            val detalleError = if (e is HttpException) "HTTP ${e.code()}" else "sin conexión"
            ResultadoMutacionNoticia(
                noticia = actualizadaLocal,
                sincronizadoConServidor = false,
                mensaje = "Actualizada localmente ($detalleError al contactar PUT /noticia/$id)."
            )
        }
    }

    override suspend fun eliminarNoticia(id: Int): ResultadoEliminacionNoticia {
        return try {
            val response = api.eliminarNoticia(id)
            if (!response.isSuccessful) {
                throw HttpException(response)
            }
            if (userPreferences != null) {
                val cacheRestante = leerCache().filterNot { it.id == id }
                userPreferences.saveCachedNoticiasJson(gson.toJson(cacheRestante))
                val localesRestantes = leerLocales().filterNot { it.id == id }
                guardarLocales(localesRestantes)
                userPreferences.removeDeletedNewsId(id)
            }
            _cambios.tryEmit(Unit)
            ResultadoEliminacionNoticia(
                sincronizadoConServidor = true,
                mensaje = "Noticia #$id eliminada de Xano."
            )
        } catch (e: Exception) {
            if (e !is IOException && e !is HttpException) throw e
            val localesRestantes = leerLocales().filterNot { it.id == id }
            guardarLocales(localesRestantes)
            userPreferences?.addDeletedNewsId(id)
            _cambios.tryEmit(Unit)
            val detalleError = if (e is HttpException) "HTTP ${e.code()}" else "sin conexión"
            ResultadoEliminacionNoticia(
                sincronizadoConServidor = false,
                mensaje = "Ocultada localmente ($detalleError al contactar DELETE /noticia/$id)."
            )
        }
    }

    private suspend fun actualizarEnCache(noticia: Noticia) {
        val prefs = userPreferences ?: return
        val cache = leerCache().toMutableList()
        val idx = cache.indexOfFirst { it.id == noticia.id }
        if (idx >= 0) {
            cache[idx] = noticia
        } else {
            cache.add(0, noticia)
        }
        prefs.saveCachedNoticiasJson(gson.toJson(cache))
    }

    private suspend fun buscarDetalleEnCacheOSinoLanzar(
        id: Int,
        errorOriginal: Exception
    ): ResultadoDetalleNoticia {
        if (userPreferences == null) throw errorOriginal
        val combinadas = combinarConLocal(leerCache())
        val encontrada = combinadas.find { it.id == id } ?: throw errorOriginal
        return ResultadoDetalleNoticia(noticia = encontrada, desdeCache = true)
    }

    private suspend fun cargarDesdeCacheOSinoLanzar(errorOriginal: Exception): ResultadoNoticias {
        if (userPreferences == null) throw errorOriginal
        val cacheadas = leerCache()
        val combinadas = combinarConLocal(cacheadas)
        if (combinadas.isEmpty()) throw errorOriginal
        return ResultadoNoticias(noticias = combinadas, desdeCache = true)
    }

    private suspend fun combinarConLocal(remotos: List<Noticia>): List<Noticia> {
        val prefs = userPreferences ?: return remotos
        val locales = leerLocales()
        val eliminadas = prefs.deletedNewsIds.first()

        val localesPorId = locales.associateBy { it.id }
        val remotosActualizados = remotos
            .filterNot { eliminadas.contains(it.id) }
            .map { remoto -> localesPorId[remoto.id] ?: remoto }

        val idsRemotos = remotos.map { it.id }.toSet()
        val soloLocales = locales.filter { !idsRemotos.contains(it.id) && !eliminadas.contains(it.id) }

        return soloLocales + remotosActualizados
    }

    private suspend fun leerCache(): List<Noticia> {
        val json = userPreferences?.cachedNoticiasJson?.first().orEmpty()
        if (json.isBlank()) return emptyList()
        return runCatching<List<Noticia>> { gson.fromJson(json, listType) ?: emptyList() }
            .getOrDefault(emptyList())
    }

    private suspend fun leerLocales(): List<Noticia> {
        val json = userPreferences?.localCustomNoticiasJson?.first().orEmpty()
        if (json.isBlank()) return emptyList()
        return runCatching<List<Noticia>> { gson.fromJson(json, listType) ?: emptyList() }
            .getOrDefault(emptyList())
    }

    private suspend fun guardarLocales(locales: List<Noticia>) {
        userPreferences?.saveLocalCustomNoticiasJson(gson.toJson(locales))
    }
}
