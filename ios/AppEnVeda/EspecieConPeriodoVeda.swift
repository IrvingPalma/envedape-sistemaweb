//
//  EspecieConPeriodoVeda.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import Foundation

struct EspecieConPeriodoVeda: Identifiable, Decodable {
    var id = UUID() // ID único para SwiftUI
    let nombreComun: String
    let nombreCientifico: String
    let fechaInicio: String
    let ubicacion: String
    let urlFoto: String
    
    enum CodingKeys: String, CodingKey {
        case nombreComun
        case nombreCientifico
        case fechaInicio = "fechaInicioVeda"
        case ubicacion
        case urlFoto
    }
}
