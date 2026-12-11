package com.example.movilesprueba.repository

import com.example.movilesprueba.model.Noticia
import com.example.movilesprueba.model.NoticiaRequest
import com.example.movilesprueba.remote.RetrofitInstance
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class fNoticiasRepositoryTest {
    private lateinit var servidor: MockWebServer
    private lateinit var repository: NoticiasRepository

    @Before
    fun preparar() {
        servidor = MockWebServer()
        servidor.start()
        val api = RetrofitInstance.crearApi(servidor.url("/api:bbuWIaQC/").toString())
        repository = NoticiasRepositoryImpl(api)
    }

    @After
    fun limpiar() {
        servidor.shutdown()
    }

    @Test
    fun `consulta GET noticia y convierte la respuesta`() = runTest {
        servidor.enqueue(
            MockResponse().setBody(
                """[{"id":3,"created_at":1795093994795,"categoria":"Ejemplo de noticia","fecha":"Nov 19, 2026","titulo":"Nuevos recursos disponibles","descripcion":"Se han agregado materiales y recursos para la consulta pública en la sección de biblioteca.","contenido_completo":"Se han incorporado nuevos documentos técnicos, guías de diseño en madera y bases de datos especializadas en la plataforma de consulta pública de CENAMAD."}]"""
            )
        )

        val resultado = repository.obtenerNoticias()

        assertEquals(
            listOf(
                Noticia(
                    id = 3,
                    categoria = "Ejemplo de noticia",
                    fecha = "Nov 19, 2026",
                    titulo = "Nuevos recursos disponibles",
                    descripcion = "Se han agregado materiales y recursos para la consulta pública en la sección de biblioteca.",
                    contenidoCompleto = "Se han incorporado nuevos documentos técnicos, guías de diseño en madera y bases de datos especializadas en la plataforma de consulta pública de CENAMAD."
                )
            ),
            resultado
        )
        val solicitud = servidor.takeRequest()
        assertEquals("GET", solicitud.method)
        assertEquals("/api:bbuWIaQC/noticia", solicitud.path)
    }

    @Test
    fun `consulta GET noticia por id y convierte detalle`() = runTest {
        servidor.enqueue(
            MockResponse().setBody(
                """{"id":1,"created_at":1795093489426,"categoria":"Sustentabilidad","fecha":"2026-11-19","titulo":"Detalle en vivo","descripcion":"Resumen","contenido_completo":"Contenido completo desde servidor"}"""
            )
        )

        val detalle = repository.obtenerNoticiaPorId(1)

        assertFalse(detalle.desdeCache)
        assertEquals(1, detalle.noticia.id)
        assertEquals("Detalle en vivo", detalle.noticia.titulo)
        val solicitud = servidor.takeRequest()
        assertEquals("GET", solicitud.method)
        assertEquals("/api:bbuWIaQC/noticia/1", solicitud.path)
    }

    @Test
    fun `propaga errores http`() = runTest {
        servidor.enqueue(MockResponse().setResponseCode(500))

        try {
            repository.obtenerNoticias()
            throw AssertionError("Se esperaba un HttpException")
        } catch (error: HttpException) {
            assertEquals(500, error.code())
        }
    }

    @Test
    fun `envia POST PUT y DELETE a los endpoints exactos de noticia`() = runTest {
        servidor.enqueue(
            MockResponse().setBody(
                """{"id":10,"categoria":"Bioproductos","fecha":"2026-12-10","titulo":"Panel bio","descripcion":"Desc","contenido_completo":"Texto"}"""
            )
        )
        val creada = repository.crearNoticia(
            NoticiaRequest(
                categoria = "Bioproductos",
                fecha = "2026-12-10",
                titulo = "Panel bio",
                descripcion = "Desc",
                contenidoCompleto = "Texto"
            )
        )
        assertTrue(creada.sincronizadoConServidor)
        assertEquals(10, creada.noticia.id)
        val reqPost = servidor.takeRequest()
        assertEquals("POST", reqPost.method)
        assertEquals("/api:bbuWIaQC/noticia", reqPost.path)

        servidor.enqueue(
            MockResponse().setBody(
                """{"id":10,"categoria":"Bioproductos","fecha":"2026-12-11","titulo":"Panel bio v2","descripcion":"Desc v2","contenido_completo":"Texto v2"}"""
            )
        )
        val actualizada = repository.actualizarNoticia(
            10,
            NoticiaRequest(
                categoria = "Bioproductos",
                fecha = "2026-12-11",
                titulo = "Panel bio v2",
                descripcion = "Desc v2",
                contenidoCompleto = "Texto v2"
            )
        )
        assertTrue(actualizada.sincronizadoConServidor)
        assertEquals("Panel bio v2", actualizada.noticia.titulo)
        val reqPut = servidor.takeRequest()
        assertEquals("PUT", reqPut.method)
        assertEquals("/api:bbuWIaQC/noticia/10", reqPut.path)

        servidor.enqueue(MockResponse().setResponseCode(200))
        val eliminada = repository.eliminarNoticia(10)
        assertTrue(eliminada.sincronizadoConServidor)
        val reqDelete = servidor.takeRequest()
        assertEquals("DELETE", reqDelete.method)
        assertEquals("/api:bbuWIaQC/noticia/10", reqDelete.path)
    }
}
