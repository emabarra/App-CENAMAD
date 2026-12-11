package com.example.movilesprueba.viewmodel

import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.repository.NoticiasRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class NoticiasViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun `una lista vacia se publica como exito`() = runTest {
        val viewModel = NoticiasViewModel(FakeRepository { emptyList() })
        advanceUntilIdle()
        assertEquals(NoticiasUiState.Exito(emptyList()), viewModel.estado.value)
    }

    @Test
    fun `un error http publica error`() = runTest {
        val viewModel = NoticiasViewModel(FakeRepository {
            throw HttpException(Response.error<Any>(500, "".toResponseBody()))
        })
        advanceUntilIdle()
        assertEquals(NoticiasUiState.Error, viewModel.estado.value)
    }

    @Test
    fun `busqueda y filtro de guardadas filtran correctamente las noticias`() = runTest {
        val noticias = listOf(
            Noticia(
                id = 1,
                categoria = "Construcción",
                fecha = "2026-11-19",
                titulo = "Torres en Mass Timber",
                descripcion = "Avances sísmicos en edificios de madera",
                contenidoCompleto = "Detalle extenso sobre torres en madera."
            ),
            Noticia(
                id = 2,
                categoria = "Eventos",
                fecha = "2026-11-20",
                titulo = "Taller comunitario forestal",
                descripcion = "Jornada abierta de difusión",
                contenidoCompleto = "Invitación a talleres regionales."
            )
        )
        val viewModel = NoticiasViewModel(FakeRepository { noticias })
        advanceUntilIdle()

        // Búsqueda por texto
        viewModel.actualizarBusqueda("Mass Timber")
        advanceUntilIdle()
        assertEquals(1, viewModel.noticiasFiltradas.value.size)
        assertEquals(1, viewModel.noticiasFiltradas.value.first().id)

        // Limpiar búsqueda y filtrar por guardadas
        viewModel.actualizarBusqueda("")
        viewModel.toggleGuardarNoticia(2)
        viewModel.seleccionarFiltro(NoticiasViewModel.FILTRO_GUARDADAS)
        advanceUntilIdle()
        assertEquals(1, viewModel.noticiasFiltradas.value.size)
        assertEquals(2, viewModel.noticiasFiltradas.value.first().id)
    }

    @Test
    fun `tiempo de lectura y eje tematico sugerido funcionan para noticias`() {
        val noticia = Noticia(
            id = 5,
            categoria = "Biblioteca",
            titulo = "Guía de construcción en madera Mass Timber",
            descripcion = "Manual técnico",
            contenidoCompleto = (1..220).joinToString(" ") { "palabra" }
        )
        assertTrue(noticia.tiempoLecturaMinutos() >= 2)
        assertEquals("Construcción en Madera", noticia.ejeTematicoSugerido())
    }

    private class FakeRepository(
        private val respuesta: suspend () -> List<Noticia>
    ) : NoticiasRepository {
        override suspend fun obtenerNoticias(): List<Noticia> = respuesta()
    }
}
