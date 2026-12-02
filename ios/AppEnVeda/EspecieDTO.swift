//
//  EspecieDTO.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import Foundation

struct EspecieDTO: Decodable, Identifiable {
    let id: Int
    let nombreComun: String
    let nombreCientifico: String
    let urlFoto: String
}
