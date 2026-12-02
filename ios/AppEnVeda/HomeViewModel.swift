//
//  HomeViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import Foundation

class HomeViewModel: ObservableObject {
    @Published var especies: [EspecieConPeriodoVeda] = []
    @Published var filtroSeleccionado: String = "mas_cercanas"
    
    func fetchEspecies(token: String) {
        guard let url = URL(string: "http://3.12.134.84/api/api/especies?filtro=\(filtroSeleccionado)") else { return }
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, _, error in
            guard let data = data, error == nil else { return }
            
            do {
                let decoded = try JSONDecoder().decode([EspecieConPeriodoVeda].self, from: data)
                DispatchQueue.main.async {
                    self.especies = decoded
                }
            } catch {
                print("Error decodificando especies: \(error)")
            }
        }.resume()
    }
}
