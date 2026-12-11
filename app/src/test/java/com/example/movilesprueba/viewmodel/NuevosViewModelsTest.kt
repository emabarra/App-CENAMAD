package com.example.movilesprueba.viewmodel

import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import com.example.movilesprueba.repository.IndicadoresRepository
import com.example.movilesprueba.repository.NoticiasRepository
import com.example.movilesprueba.repository.ProyectosRepository
import com.example.movilesprueba.repository.ResultadoEliminacionNoticia
import com.example.movilesprueba.repository.ResultadoMutacionNoticia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NuevosViewModelsTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `gestion noticias crea edita y elimina en el repositorio`() = runTest {
        val repo = InMemoryNoticiasRepository()
        val vm = GestionNoticiasViewModel(repo)
        advanceUntilIdle()
        assertEquals(1, vm.noticias.value.size)

        vm.abrirCrear()
        vm.guardarNoticia("Nueva publicación", "Bioproductos", "Resumen corto", "Cuerpo completo")
        advanceUntilIdle()
        assertEquals(2, vm.noticias.value.size)
        assertEquals("Nueva publicación", vm.noticias.value.first().titulo)

        val creada = vm.noticias.value.first()
        vm.abrirEditar(creada)
        vm.guardarNoticia("Publicación editada", "Bioproductos", "Resumen 2", "Cuerpo 2")
        advanceUntilIdle()
        assertEquals("Publicación editada", vm.noticias.value.first().titulo)

        vm.solicitarEliminar(vm.noticias.value.first())
        vm.confirmarEliminar()
        advanceUntilIdle()
        assertEquals(1, vm.noticias.value.size)
    }

    @Test
    fun `indicadores viewmodel filtra por categoria y permite fijar`() = runTest {
        val vm = IndicadoresViewModel(IndicadoresRepository())
        advanceUntilIdle()

        vm.seleccionarCategoria("Industria")
        advanceUntilIdle()
        assertTrue(vm.indicadoresFiltrados.value.all { it.categoria == "Industria" })

        val antes = vm.pinnedIds.value.contains("outreach")
        vm.togglePinIndicador("outreach")
        advanceUntilIdle()
        assertEquals(!antes, vm.pinnedIds.value.contains("outreach"))
    }

    @Test
    fun `proyectos viewmodel filtra solo seguidos`() = runTest {
        val vm = ProyectosViewModel(ProyectosRepository(), InMemoryNoticiasRepository())
        advanceUntilIdle()
        val total = vm.proyectosVisibles.value.size
        assertEquals(4, total)

        vm.toggleSoloSeguidos()
        advanceUntilIdle()
        assertEquals(1, vm.proyectosVisibles.value.size)
    }

    private class InMemoryNoticiasRepository : NoticiasRepository {
        private val items = mutableListOf(
            Noticia(
                id = 1,
                categoria = "General",
                fecha = "2026-11-19",
                titulo = "Inicial",
                descripcion = "Desc",
                contenidoCompleto = "Contenido"
            )
        )

        override suspend fun obtenerNoticias(): List<Noticia> = items.toList()

        override suspend fun crearNoticia(request: NoticiaRequest): ResultadoMutacionNoticia {
            val nueva = Noticia(
                id = (items.maxOfOrNull { it.id } ?: 0) + 1,
                categoria = request.categoria,
                fecha = request.fecha,
                titulo = request.titulo,
                descripcion = request.descripcion,
                contenidoCompleto = request.contenidoCompleto
            )
            items.add(0, nueva)
            return ResultadoMutacionNoticia(nueva, true, "OK")
        }

        override suspend fun actualizarNoticia(
            id: Int,
            request: NoticiaRequest
        ): ResultadoMutacionNoticia {
            val idx = items.indexOfFirst { it.id == id }
            val updated = Noticia(
                id = id,
                categoria = request.categoria,
                fecha = request.fecha,
                titulo = request.titulo,
                descripcion = request.descripcion,
                contenidoCompleto = request.contenidoCompleto
            )
            if (idx >= 0) items[idx] = updated
            return ResultadoMutacionNoticia(updated, true, "OK")
        }

        override suspend fun eliminarNoticia(id: Int): ResultadoEliminacionNoticia {
            items.removeAll { it.id == id }
            return ResultadoEliminacionNoticia(true, "OK")
        }
    }
}
