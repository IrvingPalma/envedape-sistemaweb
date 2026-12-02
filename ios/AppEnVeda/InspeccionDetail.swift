//
//  InspeccionDetail.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 9/04/25.
//

struct InspeccionDetail: Decodable {
    let urlFotoEmbarcacion: String
    let nombreEmbarcacion: String
    let fechaInspeccion: String
    let ubicacion: String
    let estadoVeda: String
    let matricula: String
    let tripulacion: Int
    let carga: Double
    let celular: String
    
    let multas: [Multa]?  // array de multas (puede estar vacío si no hay casos)
}

struct Multa: Decodable, Hashable {
    let nombreEspecie: String
    let peso: Double
    let fechaInicioVeda: String
    let fechaFinVeda: String
    let urlFotoEvidencia: String
}
