//
//  EspecieVedaDTO.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import Foundation

struct EspecieVedaDTO: Decodable, Identifiable {
    // Generamos un UUID local si tu backend no da 'id'
    let id = UUID()
    let nombreComun: String
    let urlFoto: String
    let fechaInicio: String
    let fechaFin: String
}
