package com.example.movilesprueba.repository

import com.example.movilesprueba.model.Proyecto

class ProyectosRepository {

    fun obtenerProyectos(): List<Proyecto> = listOf(
        Proyecto(
            id = "proj_mass_timber",
            nombre = "Torres en Madera de 15+ Pisos (Mass Timber)",
            ejeNumero = "03",
            ejeTitulo = "Construcción en Madera",
            estado = "En ejecución · Fase Experimental",
            progreso = 0.72f,
            responsable = "Área de Estructuras CENAMAD",
            ubicacion = "Campus San Joaquín UC, Santiago",
            resumen = "Desarrollo y validación sísmica, acústica y térmica de sistemas constructivos híbridos y CLT para edificaciones en altura en Chile.",
            ultimoHito = "Ensayo de conexiones estructurales de alta resistencia completado con éxito.",
            actualizadoHace = "Actualizado esta semana",
            temaRelacionado = "Construcción en Madera"
        ),
        Proyecto(
            id = "proj_resiliencia_bosques",
            nombre = "Resiliencia Forestal y Captura de Carbono",
            ejeNumero = "01",
            ejeTitulo = "Sustentabilidad y Productividad Forestal",
            estado = "Monitoreo activo en terreno",
            progreso = 0.64f,
            responsable = "Equipo Silvicultura y Clima",
            ubicacion = "Regiones del Biobío, Maule y La Araucanía",
            resumen = "Evaluación hídrica y estrategias de prevención ante incendios forestales para optimizar la productividad y captura de CO₂ en plantaciones y bosque nativo.",
            ultimoHito = "Nuevo boletín de métricas hídricas disponible para regiones centro-sur.",
            actualizadoHace = "Hace 4 días",
            temaRelacionado = "Sustentabilidad Forestal"
        ),
        Proyecto(
            id = "proj_bioproductos",
            nombre = "Revalorización de Subproductos Madereros",
            ejeNumero = "02",
            ejeTitulo = "Bioproductos de Valor Agregado",
            estado = "Validación con industria",
            progreso = 0.58f,
            responsable = "Laboratorio de Bioproductos",
            ubicacion = "Santiago / Concepción",
            resumen = "Transformación de aserrín, virutas y cortezas en aislantes térmicos, adhesivos ecológicos y materiales de alto valor para la bioeconomía.",
            ultimoHito = "Prototipo de panel aislante bio-basado superó pruebas térmicas de laboratorio.",
            actualizadoHace = "Hace 1 semana",
            temaRelacionado = "Bioproductos"
        ),
        Proyecto(
            id = "proj_digital_bim",
            nombre = "Digitalización BIM y Biblioteca Técnica Abierta",
            ejeNumero = "04",
            ejeTitulo = "Herramientas Integradoras",
            estado = "Despliegue público",
            progreso = 0.85f,
            responsable = "Transferencia y Comunicaciones",
            ubicacion = "Plataforma Nacional CENAMAD",
            resumen = "Estandarización digital de guías de diseño estructural, modelos colaborativos industrializados y formación de capital humano técnico.",
            ultimoHito = "Incorporación de nuevas guías de diseño y base de datos pública.",
            actualizadoHace = "Hace 2 días",
            temaRelacionado = "Biblioteca y Recursos"
        )
    )
}
