//
//  BookViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

class BookViewModel: ObservableObject {
    @Published var favoriteSpecies: [EspecieDTO] = []
    @Published var allSpecies: [EspecieDTO] = []
    
    // índice del carrusel "Mis favoritos"
    @Published var currentFavoriteIndex = 0
    
    func fetchFavoriteSpecies(token: String, inspectorId: Int) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/especies/favoritas/\(inspectorId)") else { return }
        
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let data = data, error == nil {
                do {
                    let jsonArray = try JSONDecoder().decode([EspecieDTO].self, from: data)
                    DispatchQueue.main.async {
                        self.favoriteSpecies = jsonArray
                        // Reiniciamos el índice si está fuera de rango
                        if self.currentFavoriteIndex >= jsonArray.count {
                            self.currentFavoriteIndex = 0
                        }
                    }
                } catch {
                    print("Error al parsear favoritas:", error)
                }
            } else {
                print("Error al llamar fetchFavoriteSpecies:", error?.localizedDescription ?? "")
            }
        }.resume()
    }
    
    func fetchAllSpecies(token: String) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/especies/todas") else { return }
        
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let data = data, error == nil {
                do {
                    let jsonArray = try JSONDecoder().decode([EspecieDTO].self, from: data)
                    DispatchQueue.main.async {
                        self.allSpecies = jsonArray
                    }
                } catch {
                    print("Error al parsear todas las especies:", error)
                }
            } else {
                print("Error al llamar fetchAllSpecies:", error?.localizedDescription ?? "")
            }
        }.resume()
    }
}
