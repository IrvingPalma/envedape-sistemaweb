//
//  InspeccionDetailViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 9/04/25.
//

import SwiftUI

class InspeccionDetailViewModel: ObservableObject {
    @Published var detalle: InspeccionDetail?
    
    // Método para realizar la llamada a /inspecciones/detalle/{id}
    func fetchInspeccionDetalle(inspeccionId: Int, token: String) {
        let baseURL = "http://3.12.134.84/api"
        let urlString = "\(baseURL)/inspecciones/detalle/\(inspeccionId)"
        guard let url = URL(string: urlString) else {
            print("URL mal formada: \(urlString)")
            return
        }
        
        var request = URLRequest(url: url)
        request.httpMethod = "GET"
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let error = error {
                print("Error en la petición: \(error.localizedDescription)")
                return
            }
            
            guard let data = data else {
                print("No se recibió data en la respuesta.")
                return
            }
            
            do {
                // Parseamos el JSON a nuestro struct InspeccionDetail
                let parsed = try JSONDecoder().decode(InspeccionDetail.self, from: data)
                DispatchQueue.main.async {
                    self.detalle = parsed
                }
            } catch {
                print("Error parseando el JSON: \(error)")
            }
        }.resume()
    }
}
