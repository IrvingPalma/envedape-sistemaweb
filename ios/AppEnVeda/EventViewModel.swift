//
//  EventViewModel.swift
//  AppEnVeda
//
//  Created by Carlos Irving Palma Salas on 8/04/25.
//

import SwiftUI

class EventViewModel: ObservableObject {
    @Published var currentMonth: Int = 5  // Por ejemplo, mayo (inicial)
    @Published var especies: [EspecieVedaDTO] = []
    @Published var isEmpty: Bool = false
    
    func fetchEspeciesByMonth(token: String, month: Int) {
        guard let url = URL(string: "\(ApiConfig.baseUrl)/api/especies/mes/\(month)") else { return }
        
        var request = URLRequest(url: url)
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            if let data = data, error == nil {
                do {
                    let json = try JSONDecoder().decode([EspecieVedaDTO].self, from: data)
                    DispatchQueue.main.async {
                        self.especies = json
                        self.isEmpty = json.isEmpty
                    }
                } catch {
                    print("Error decodificando:", error)
                }
            } else {
                print("Error en fetchEspeciesByMonth:", error?.localizedDescription ?? "")
            }
        }.resume()
    }
    
    func getMonthNameES(_ month: Int) -> String {
        // Usa Calendar para generar el nombre
        let calendar = Calendar(identifier: .gregorian)
        var comps = DateComponents()
        comps.month = month
        comps.day = 1
        // Asumimos año 2023
        comps.year = 2023
        
        if let date = calendar.date(from: comps) {
            let formatter = DateFormatter()
            formatter.locale = Locale(identifier: "es_ES")
            formatter.dateFormat = "LLLL" // mes en letras
            return formatter.string(from: date).capitalized
        }
        return "Desconocido"
    }
}
