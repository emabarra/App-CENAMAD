package com.example.movilesprueba.repository

data class IndicadorItem(
    val id: String,
    val cifra: Int,
    val metaAnual: Int,
    val titulo: String,
    val categoria: String,
    val descripcionImpacto: String
)

class IndicadoresRepository {

    fun obtenerIndicadores(): List<IndicadorItem> = listOf(
        IndicadorItem(
            id = "publicaciones",
            cifra = 224,
            metaAnual = 250,
            titulo = "Publicaciones científicas",
            categoria = "Ciencia",
            descripcionImpacto = "Artículos indexados en ingeniería en madera, silvicultura y bioproductos."
        ),
        IndicadorItem(
            id = "ponencias",
            cifra = 265,
            metaAnual = 300,
            titulo = "Ponencias nacionales e internacionales",
            categoria = "Ciencia",
            descripcionImpacto = "Presentaciones en congresos y simposios de construcción sustentable."
        ),
        IndicadorItem(
            id = "redes",
            cifra = 86,
            metaAnual = 100,
            titulo = "Redes de colaboración",
            categoria = "Vinculación",
            descripcionImpacto = "Alianzas activas con universidades, centros internacionales y sector público."
        ),
        IndicadorItem(
            id = "postdoctorados",
            cifra = 13,
            metaAnual = 18,
            titulo = "Postdoctorados",
            categoria = "Formación",
            descripcionImpacto = "Investigadores postdoctorales dedicados a bioeconomía forestal."
        ),
        IndicadorItem(
            id = "doctorados",
            cifra = 9,
            metaAnual = 15,
            titulo = "Doctorados finalizados",
            categoria = "Formación",
            descripcionImpacto = "Tesis doctorales completadas en líneas estratégicas de CENAMAD."
        ),
        IndicadorItem(
            id = "magister",
            cifra = 67,
            metaAnual = 80,
            titulo = "Magíster finalizados",
            categoria = "Formación",
            descripcionImpacto = "Especialistas formados en diseño estructural y procesos madereros."
        ),
        IndicadorItem(
            id = "programas",
            cifra = 15,
            metaAnual = 20,
            titulo = "Programas de postgrado",
            categoria = "Formación",
            descripcionImpacto = "Programas articulados con universidades asociadas del centro."
        ),
        IndicadorItem(
            id = "patentes",
            cifra = 20,
            metaAnual = 25,
            titulo = "Patentes solicitadas y otorgadas",
            categoria = "Industria",
            descripcionImpacto = "Propiedad intelectual en adhesivos, conectores y bioproductos."
        ),
        IndicadorItem(
            id = "industria",
            cifra = 53,
            metaAnual = 65,
            titulo = "Proyectos con la industria",
            categoria = "Industria",
            descripcionImpacto = "Iniciativas de transferencia tecnológica junto a empresas constructoras y forestales."
        ),
        IndicadorItem(
            id = "outreach",
            cifra = 276,
            metaAnual = 320,
            titulo = "Actividades de outreach y difusión",
            categoria = "Vinculación",
            descripcionImpacto = "Talleres abiertos, seminarios regionales y charlas comunitarias."
        )
    )
}
