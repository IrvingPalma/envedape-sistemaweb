//
//  InspeccionDTO.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 9/04/25.
//

import Foundation

struct InspeccionDTO: Identifiable, Decodable {
    let id: Int
    let nombreEmbarcacion: String
    let fecha: String
    let resultado: Bool
    let matricula: String
    let urlFoto: String
}
